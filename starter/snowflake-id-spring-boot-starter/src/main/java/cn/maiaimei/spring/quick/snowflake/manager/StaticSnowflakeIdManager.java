package cn.maiaimei.spring.quick.snowflake.manager;

import cn.maiaimei.common.core.exception.SystemException;
import cn.maiaimei.spring.quick.snowflake.properties.SnowflakeIdGeneratorProperties;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

@Slf4j
public class StaticSnowflakeIdManager implements ApplicationRunner {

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
  private final SnowflakeIdGeneratorProperties properties;
  private final long datacenterId;
  private final long workerId;

  public StaticSnowflakeIdManager(SnowflakeIdGeneratorProperties properties) {
    this.properties = properties;
    this.datacenterId = properties.getStaticConfig().getDatacenterId();
    this.workerId = properties.getStaticConfig().getWorkerId();
    validateConfiguration();
  }

  private void validateConfiguration() {
    if (datacenterId < 0 || datacenterId > MAX_DATACENTER_ID) {
      throw new IllegalArgumentException(
          String.format("Datacenter ID must be between 0 and %d, got: %d", MAX_DATACENTER_ID,
              datacenterId));
    }
    if (workerId < 0 || workerId > MAX_WORKER_ID) {
      throw new IllegalArgumentException(
          String.format("Worker ID must be between 0 and %d, got: %d", MAX_WORKER_ID, workerId));
    }
  }

  @Override
  public void run(ApplicationArguments args) {
    log.info("Snowflake ID Manager initialized in STATIC mode: datacenterId={}, workerId={}",
        datacenterId, workerId);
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

    synchronized (StaticSnowflakeIdManager.class) {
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
}