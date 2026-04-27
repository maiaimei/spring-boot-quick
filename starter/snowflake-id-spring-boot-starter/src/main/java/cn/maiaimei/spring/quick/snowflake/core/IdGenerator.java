package cn.maiaimei.spring.quick.snowflake.core;

import cn.maiaimei.common.core.constants.DateFormatConstants;
import cn.maiaimei.common.core.exception.SystemException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Utility class for generating unique IDs based on Snowflake algorithm.
 * <p>
 * ID format (64 bits):
 * - Timestamp (41 bits): milliseconds since custom epoch (~69 years)
 * - Datacenter ID (5 bits): supports up to 32 datacenters/clusters
 * - Worker ID (5 bits): supports up to 32 workers/pods per datacenter
 * - Sequence (12 bits): sequence number per millisecond, supports up to 4096 IDs/ms
 * <p>
 * Total: 1 + 41 + 5 + 5 + 12 = 64 bits
 */
public final class IdGenerator {

    /**
     * Custom epoch (2024-01-01 00:00:00 UTC)
     */
    private static final long EPOCH = 1704067200000L;

    /**
     * Number of bits for each component
     */
    private static final long DATACENTER_ID_BITS = 5L;
    private static final long WORKER_ID_BITS = 5L;
    private static final long SEQUENCE_BITS = 12L;

    /**
     * Bit shift amounts
     */
    private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;
    private static final long DATACENTER_ID_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;
    private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATACENTER_ID_BITS;

    /**
     * Maximum values for each component
     */
    private static final long MAX_DATACENTER_ID = ~(-1L << DATACENTER_ID_BITS);
    private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);
    private static final long MAX_SEQUENCE = ~(-1L << SEQUENCE_BITS);

    /**
     * Default Datacenter ID and Worker ID from system properties or environment variables.
     */
    private static final long DEFAULT_DATACENTER_ID = Long.parseLong(
            System.getProperty("snowflake.datacenter-id",
                    System.getenv("SNOWFLAKE_DATACENTER_ID") != null ? System.getenv(
                            "SNOWFLAKE_DATACENTER_ID") : "0"));
    private static final long DEFAULT_WORKER_ID = Long.parseLong(
            System.getProperty("snowflake.worker-id",
                    System.getenv("SNOWFLAKE_WORKER_ID") != null ? System.getenv("SNOWFLAKE_WORKER_ID")
                            : "0"));
    /**
     * Atomic counter for sequence number
     */
    private static final AtomicLong SEQUENCE = new AtomicLong(0);
    /**
     * Current Datacenter ID and Worker ID (can be overridden by managers).
     */
    private static volatile long datacenterId = DEFAULT_DATACENTER_ID;
    private static volatile long workerId = DEFAULT_WORKER_ID;
    /**
     * Last timestamp when ID was generated
     */
    private static volatile long lastTimestamp = -1L;

    /**
     * Private constructor to prevent instantiation.
     */
    private IdGenerator() {
        validateConfiguration(DEFAULT_DATACENTER_ID, DEFAULT_WORKER_ID);
    }

    /**
     * Sets datacenter ID and worker ID dynamically. Can be called by managers to override default
     * values.
     *
     * @param newDatacenterId the new datacenter ID
     * @param newWorkerId     the new worker ID
     * @throws IllegalArgumentException if values are out of valid range
     */
    public static void configure(long newDatacenterId, long newWorkerId) {
        validateConfiguration(newDatacenterId, newWorkerId);
        datacenterId = newDatacenterId;
        workerId = newWorkerId;
    }

    /**
     * Validates datacenter and worker ID configuration.
     */
    private static void validateConfiguration(long dcId, long wkId) {
        if (dcId < 0 || dcId > MAX_DATACENTER_ID) {
            throw new IllegalArgumentException(
                    String.format("Datacenter ID must be between 0 and %d, got: %d", MAX_DATACENTER_ID,
                            dcId));
        }
        if (wkId < 0 || wkId > MAX_WORKER_ID) {
            throw new IllegalArgumentException(
                    String.format("Worker ID must be between 0 and %d, got: %d", MAX_WORKER_ID, wkId));
        }
    }

    /**
     * Generates the next unique ID using Snowflake algorithm.
     *
     * @return unique ID as BigDecimal
     * @throws SystemException if clock moves backwards
     */
    public static BigDecimal nextId() {
        // Get current timestamp
        long timestamp = System.currentTimeMillis();

        // Clock rollback detection
        if (timestamp < lastTimestamp) {
            long offset = lastTimestamp - timestamp;
            if (offset <= 5) {
                // Wait for clock to catch up (tolerance within 5ms)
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

        synchronized (IdGenerator.class) {
            if (timestamp == lastTimestamp) {
                // Same millisecond, increment sequence
                long sequence = SEQUENCE.incrementAndGet();
                if (sequence > MAX_SEQUENCE) {
                    // Sequence exhausted, wait for next millisecond
                    do {
                        timestamp = System.currentTimeMillis();
                    } while (timestamp <= lastTimestamp);
                    SEQUENCE.set(0);
                }
            } else {
                // New millisecond, reset sequence
                SEQUENCE.set(0);
            }

            lastTimestamp = timestamp;

            // Build the ID
            long id = ((timestamp - EPOCH) << TIMESTAMP_SHIFT)
                    | (datacenterId << DATACENTER_ID_SHIFT)
                    | (workerId << WORKER_ID_SHIFT)
                    | SEQUENCE.get();

            return new BigDecimal(id);
        }
    }

    /**
     * Extracts timestamp from generated ID.
     *
     * @param id the generated ID
     * @return timestamp in milliseconds since epoch
     */
    public static long extractTimestamp(long id) {
        return ((id >> TIMESTAMP_SHIFT) & ~(-1L << 41)) + EPOCH;
    }

    /**
     * Extracts datacenter ID from generated ID.
     *
     * @param id the generated ID
     * @return datacenter ID
     */
    public static long extractDatacenterId(long id) {
        return (id >> DATACENTER_ID_SHIFT) & MAX_DATACENTER_ID;
    }

    /**
     * Extracts worker ID from generated ID.
     *
     * @param id the generated ID
     * @return worker ID
     */
    public static long extractWorkerId(long id) {
        return (id >> WORKER_ID_SHIFT) & MAX_WORKER_ID;
    }

    /**
     * Extracts sequence number from generated ID.
     *
     * @param id the generated ID
     * @return sequence number
     */
    public static long extractSequence(long id) {
        return id & MAX_SEQUENCE;
    }

    /**
     * Converts timestamp to readable date time string.
     *
     * @param timestamp milliseconds since epoch
     * @return formatted date time string
     */
    public static String formatTimestamp(long timestamp) {
        return LocalDateTime.ofInstant(
                Instant.ofEpochMilli(timestamp),
                ZoneId.systemDefault()
        ).format(
                DateTimeFormatter.ofPattern(DateFormatConstants.DATE_TIME_WITH_MILLIS_WITHOUT_SEPARATOR));
    }

    /**
     * Gets current datacenter ID.
     *
     * @return datacenter ID
     */
    public static long getDatacenterId() {
        return datacenterId;
    }

    /**
     * Gets current worker ID.
     *
     * @return worker ID
     */
    public static long getWorkerId() {
        return workerId;
    }

    /**
     * Gets default datacenter ID.
     *
     * @return default datacenter ID
     */
    public static long getDefaultDatacenterId() {
        return DEFAULT_DATACENTER_ID;
    }

    /**
     * Gets default worker ID.
     *
     * @return default worker ID
     */
    public static long getDefaultWorkerId() {
        return DEFAULT_WORKER_ID;
    }

    /**
     * Gets maximum datacenter ID value.
     *
     * @return maximum datacenter ID
     */
    public static long getMaxDatacenterId() {
        return MAX_DATACENTER_ID;
    }

    /**
     * Gets maximum worker ID value.
     *
     * @return maximum worker ID
     */
    public static long getMaxWorkerId() {
        return MAX_WORKER_ID;
    }

    /**
     * Gets maximum sequence value.
     *
     * @return maximum sequence
     */
    public static long getMaxSequence() {
        return MAX_SEQUENCE;
    }

    /**
     * Prints current configuration information.
     *
     * @return configuration info string
     */
    public static String getConfigInfo() {
        return String.format(
                "SnowflakeIdGenerator Config: datacenterId=%d/%d, workerId=%d/%d, sequence=%d, epoch=%d",
                datacenterId, MAX_DATACENTER_ID,
                workerId, MAX_WORKER_ID,
                MAX_SEQUENCE,
                EPOCH
        );
    }

}
