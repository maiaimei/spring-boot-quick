package cn.maiaimei.spring.quick.snowflake.manager;

import cn.maiaimei.common.core.exception.SystemException;
import cn.maiaimei.spring.quick.snowflake.config.TableInitializer;
import cn.maiaimei.spring.quick.snowflake.properties.SnowflakeIdGeneratorProperties;
import jakarta.annotation.PreDestroy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;

@Slf4j
public class DatabaseSnowflakeIdManager implements ApplicationRunner, InitializingBean {

  private static final AtomicLong SEQUENCE = new AtomicLong(0);
  private static final long EPOCH = 1704067200000L;
  private static final long DATACENTER_ID_BITS = 5L;
  private static final long WORKER_ID_BITS = 5L;
  private static final long SEQUENCE_BITS = 12L;
  private static final long MAX_DATACENTER_ID = ~(-1L << DATACENTER_ID_BITS);
  private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);
  private static final long MAX_SEQUENCE = ~(-1L << SEQUENCE_BITS);
  private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;
  private static final long DATACENTER_ID_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;
  private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATACENTER_ID_BITS;
  private static volatile long lastTimestamp = -1L;
  private final JdbcTemplate jdbcTemplate;
  private final SnowflakeIdGeneratorProperties properties;
  private final String applicationName;
  private final String instanceId;
  private volatile Long datacenterId;
  private volatile Long workerId;

  public DatabaseSnowflakeIdManager(
      JdbcTemplate jdbcTemplate,
      SnowflakeIdGeneratorProperties properties,
      String applicationName) {
    this.jdbcTemplate = jdbcTemplate;
    this.properties = properties;
    this.applicationName = applicationName;
    this.instanceId = UUID.randomUUID().toString();
  }

  @Override
  public void afterPropertiesSet() {
    if (properties.getDatabase().isAutoCreateTable()) {
      TableInitializer initializer = new TableInitializer(
          jdbcTemplate,
          properties.getDatabase().getTableName()
      );
      initializer.initialize();
    }
  }

  @Override
  public void run(ApplicationArguments args) {
    allocateWorkerIds();
    log.info("Snowflake ID Manager initialized: datacenterId={}, workerId={}, instanceId={}",
        datacenterId, workerId, instanceId);
  }

  private void allocateWorkerIds() {
    try {
      String selectSql = String.format(
          "SELECT datacenter_id, worker_id FROM %s WHERE application_name = ? AND instance_id = ? AND status = 'ACTIVE'",
          properties.getDatabase().getTableName()
      );

      var result = jdbcTemplate.queryForMap(selectSql, applicationName, instanceId);

      if (!result.isEmpty()) {
        this.datacenterId = ((Number) result.get("datacenter_id")).longValue();
        this.workerId = ((Number) result.get("worker_id")).longValue();
        updateHeartbeat();
        log.info("Reused existing worker allocation");
      } else {
        allocateNewWorkerIds();
      }
    } catch (Exception e) {
      throw new SystemException("Failed to allocate worker IDs", e);
    }
  }

  private void allocateNewWorkerIds() {
    String findAvailableSql = """
        SELECT dc.id as datacenter_id, w.worker_id
        FROM (SELECT 0 as id UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4
              UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9
              UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14
              UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19
              UNION SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24
              UNION SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29
              UNION SELECT 30 UNION SELECT 31) dc
        CROSS JOIN (SELECT 0 as worker_id UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4
                   UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9
                   UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14
                   UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19
                   UNION SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24
                   UNION SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29
                   UNION SELECT 30 UNION SELECT 31) w
        WHERE NOT EXISTS (
            SELECT 1 FROM %s swa
            WHERE swa.datacenter_id = dc.id 
            AND swa.worker_id = w.worker_id
            AND swa.status = 'ACTIVE'
        )
        ORDER BY dc.id, w.worker_id
        LIMIT 1
        """;

    try {
      String querySql = String.format(findAvailableSql, properties.getDatabase().getTableName());
      var result = jdbcTemplate.queryForMap(querySql);
      this.datacenterId = ((Number) result.get("datacenter_id")).longValue();
      this.workerId = ((Number) result.get("worker_id")).longValue();

      String insertSql = String.format(
          "INSERT INTO %s (application_name, instance_id, datacenter_id, worker_id, status, last_heartbeat) VALUES (?, ?, ?, ?, 'ACTIVE', ?)",
          properties.getDatabase().getTableName()
      );
      jdbcTemplate.update(insertSql, applicationName, instanceId,
          datacenterId, workerId, LocalDateTime.now());

      log.info("Allocated new worker IDs: datacenterId={}, workerId={}", datacenterId, workerId);
    } catch (Exception e) {
      throw new SystemException("No available worker IDs in database", e);
    }
  }

  private void updateHeartbeat() {
    String sql = String.format(
        "UPDATE %s SET last_heartbeat = ? WHERE instance_id = ?",
        properties.getDatabase().getTableName()
    );
    jdbcTemplate.update(sql, LocalDateTime.now(), instanceId);
  }

  @PreDestroy
  public void releaseWorkerIds() {
    try {
      String sql = String.format(
          "UPDATE %s SET status = 'RELEASED' WHERE instance_id = ?",
          properties.getDatabase().getTableName()
      );
      jdbcTemplate.update(sql, instanceId);
      log.info("Released worker IDs: datacenterId={}, workerId={}", datacenterId, workerId);
    } catch (Exception e) {
      log.error("Failed to release worker IDs", e);
    }
  }

  public BigDecimal nextId() {
    long timestamp = System.currentTimeMillis();

    if (timestamp < lastTimestamp) {
      long offset = lastTimestamp - timestamp;
      if (offset <= 5) {
        try {
          Thread.sleep(offset << 1);
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
        timestamp = System.currentTimeMillis();
        if (timestamp < lastTimestamp) {
          throw new SystemException("Clock moved backwards. Refusing to generate ID for "
              + offset + " milliseconds");
        }
      } else {
        throw new SystemException("Clock moved backwards. Refusing to generate ID for "
            + offset + " milliseconds");
      }
    }

    synchronized (DatabaseSnowflakeIdManager.class) {
      if (timestamp == lastTimestamp) {
        long sequence = SEQUENCE.incrementAndGet();
        if (sequence > MAX_SEQUENCE) {
          do {
            timestamp = System.currentTimeMillis();
          } while (timestamp <= lastTimestamp);
          SEQUENCE.set(0);
        }
      } else {
        SEQUENCE.set(0);
      }

      lastTimestamp = timestamp;

      long id = ((timestamp - EPOCH) << TIMESTAMP_SHIFT)
          | (datacenterId << DATACENTER_ID_SHIFT)
          | (workerId << WORKER_ID_SHIFT)
          | SEQUENCE.get();

      return new BigDecimal(id);
    }
  }

  public Long getDatacenterId() {
    return datacenterId;
  }

  public Long getWorkerId() {
    return workerId;
  }

  public String getInstanceId() {
    return instanceId;
  }
}