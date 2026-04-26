package cn.maiaimei.spring.quick.snowflake.manager;

import cn.maiaimei.common.core.exception.SystemException;
import cn.maiaimei.spring.quick.snowflake.config.TableInitializer;
import cn.maiaimei.spring.quick.snowflake.properties.SnowflakeIdGeneratorProperties;
import cn.maiaimei.spring.quick.snowflake.util.IdGenerator;
import jakarta.annotation.PreDestroy;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Database Snowflake ID Manager.
 */
@Slf4j
public class DatabaseSnowflakeIdManager implements ApplicationRunner {

  /**
   * JdbcTemplate.
   */
  private final JdbcTemplate jdbcTemplate;

  /**
   * Snowflake ID Generator properties.
   */
  private final SnowflakeIdGeneratorProperties properties;

  /**
   * Application name.
   */
  private final String applicationName;

  /**
   * Instance ID.
   */
  private final String instanceId;

  /**
   * Datacenter ID.
   */
  private volatile Long datacenterId;

  /**
   * Worker ID.
   */
  private volatile Long workerId;

  /**
   * Constructor for Database Snowflake ID Manager.
   *
   * @param jdbcTemplate    JdbcTemplate
   * @param properties      Snowflake ID Generator properties
   * @param applicationName Application name
   */
  public DatabaseSnowflakeIdManager(
      JdbcTemplate jdbcTemplate,
      SnowflakeIdGeneratorProperties properties,
      String applicationName) {
    this.jdbcTemplate = jdbcTemplate;
    this.properties = properties;
    this.applicationName = applicationName;
    this.instanceId = UUID.randomUUID().toString();
  }

  /**
   * Initialize Snowflake ID Manager.
   *
   * @param args Application arguments
   */
  @Override
  public void run(ApplicationArguments args) {
    initializeTable();
    allocateWorkerIds();
    IdGenerator.configure(datacenterId, workerId);
    log.info("Snowflake ID Manager initialized: datacenterId={}, workerId={}, instanceId={}",
        datacenterId, workerId, instanceId);
  }

  /**
   * Initialize snowflake worker allocation table.
   */
  private void initializeTable() {
    if (properties.getDatabase().isAutoCreateTable()) {
      TableInitializer initializer = new TableInitializer(
          jdbcTemplate,
          properties.getDatabase().getTableName(),
          properties.getDatabase().getDatabaseType(),
          properties.getDatabase().getCustomCreateTableSql()
      );
      initializer.initialize();
    }
  }

  /**
   * Allocate worker IDs.
   */
  private void allocateWorkerIds() {
    try {
      String selectSql = String.format(
          "SELECT datacenter_id, worker_id FROM %s WHERE application_name = ? AND instance_id = ? AND status = 'ACTIVE'",
          properties.getDatabase().getTableName()
      );

      var result = jdbcTemplate.queryForMap(selectSql, applicationName, instanceId);

      if (!result.isEmpty()) {
        this.datacenterId = ((Number) Objects.requireNonNull(
            result.get("datacenter_id"))).longValue();
        this.workerId = ((Number) Objects.requireNonNull(result.get("worker_id"))).longValue();
        updateHeartbeat();
        log.info("Reused existing worker allocation");
      } else {
        allocateNewWorkerIds();
      }
    } catch (Exception e) {
      throw new SystemException("Failed to allocate worker IDs", e);
    }
  }

  /**
   * Allocate new worker IDs.
   */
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
      this.datacenterId = ((Number) Objects.requireNonNull(
          result.get("datacenter_id"))).longValue();
      this.workerId = ((Number) Objects.requireNonNull(result.get("worker_id"))).longValue();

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

  /**
   * Update heartbeat.
   */
  private void updateHeartbeat() {
    String sql = String.format(
        "UPDATE %s SET last_heartbeat = ? WHERE instance_id = ?",
        properties.getDatabase().getTableName()
    );
    jdbcTemplate.update(sql, LocalDateTime.now(), instanceId);
  }

  /**
   * Release worker IDs.
   */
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

}