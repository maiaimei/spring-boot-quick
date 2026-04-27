package cn.maiaimei.spring.quick.snowflake.util;

import cn.maiaimei.spring.quick.snowflake.core.IdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

@Slf4j
public class IdGeneratorTest {

    @Test
    public void testGenerateSnowflakeIdAndExtractComponents() {
        // Set datacenter ID and worker ID for testing
        System.setProperty("snowflake.datacenter-id", "1");
        System.setProperty("snowflake.worker-id", "1");

        // Generate a unique ID
        final BigDecimal id = IdGenerator.nextId();
        // Convert the ID to a long value for component extraction
        final long idAsLong = id.longValue();
        // Extract components from the ID
        final long timestamp = IdGenerator.extractTimestamp(idAsLong);
        final long datacenterId = IdGenerator.extractDatacenterId(idAsLong);
        final long workerId = IdGenerator.extractWorkerId(idAsLong);
        final long sequence = IdGenerator.extractSequence(idAsLong);
        // Print the components
        log.info("id: {}", id);
        log.info("timestamp: {}, formatTimestamp: {}", timestamp,
                IdGenerator.formatTimestamp(timestamp));
        log.info("datacenterId: {}", datacenterId);
        log.info("workerId: {}", workerId);
        log.info("sequence: {}", sequence);
    }

}