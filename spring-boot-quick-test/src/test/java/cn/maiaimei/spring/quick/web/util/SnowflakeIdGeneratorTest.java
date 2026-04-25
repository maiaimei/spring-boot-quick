package cn.maiaimei.spring.quick.web.util;

import java.math.BigDecimal;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@Slf4j
public class SnowflakeIdGeneratorTest {

  @BeforeAll
  public static void setUp() {
    System.setProperty("snowflake.machine-id", "1");
  }

  @Test
  public void testGenerateSnowflakeIdAndExtractComponents() {
    final BigDecimal id = SnowflakeIdGenerator.nextId();
    final long idAsLong = id.longValue();
    final long timestamp = SnowflakeIdGenerator.extractTimestamp(idAsLong);
    final long machineId = SnowflakeIdGenerator.extractMachineId(idAsLong);
    final long sequence = SnowflakeIdGenerator.extractSequence(idAsLong);
    log.info("id: {}", id);
    log.info("timestamp: {}, formatTimestamp: {}", timestamp, SnowflakeIdGenerator.formatTimestamp(timestamp));
    log.info("machineId: {}", machineId);
    log.info("sequence: {}", sequence);
  }

}
