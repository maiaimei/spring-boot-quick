package cn.maiaimei.spring.quick.web.util;

import cn.maiaimei.commons.constants.DateFormatConstants;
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
 * - Machine ID (10 bits): datacenter (5 bits) + worker (5 bits), supports up to 1024 nodes
 * - Sequence (12 bits): sequence number per millisecond, supports up to 4096 IDs/ms
 * <p>
 * Total: 1 + 41 + 10 + 12 = 64 bits
 */
public final class SnowflakeIdGenerator {

  /**
   * Custom epoch (2024-01-01 00:00:00 UTC)
   */
  private static final long EPOCH = 1704067200000L;

  /**
   * Number of bits for each component
   */
  private static final long MACHINE_ID_BITS = 10L;
  private static final long SEQUENCE_BITS = 12L;

  /**
   * Maximum values for each component
   */
  private static final long MAX_MACHINE_ID = ~(-1L << MACHINE_ID_BITS);
  private static final long MAX_SEQUENCE = ~(-1L << SEQUENCE_BITS);

  /**
   * Bit shift amounts
   */
  private static final long MACHINE_ID_SHIFT = SEQUENCE_BITS;
  private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + MACHINE_ID_BITS;

  /**
   * Atomic counter for sequence number
   */
  private static final AtomicLong SEQUENCE = new AtomicLong(0);
  
  /**
   * Last timestamp when ID was generated
   */
  private static volatile long lastTimestamp = -1L;

  private static final long MACHINE_ID = Long.parseLong(
      System.getProperty("snowflake.machine-id", "0"));

  private SnowflakeIdGenerator() {
    throw new UnsupportedOperationException("Utility class cannot be instantiated");
  }

  /**
   * Generates the next unique ID using Snowflake algorithm.
   *
   * @return unique ID as BigDecimal
   * @throws RuntimeException if clock moves backwards
   */
  public static BigDecimal nextId() {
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
          throw new RuntimeException("Clock moved backwards. Refusing to generate ID for "
              + offset + " milliseconds");
        }
      } else {
        throw new RuntimeException("Clock moved backwards. Refusing to generate ID for "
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
          | (MACHINE_ID << MACHINE_ID_SHIFT)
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
   * Extracts machine ID from generated ID.
   *
   * @param id the generated ID
   * @return machine ID
   */
  public static long extractMachineId(long id) {
    return (id >> MACHINE_ID_SHIFT) & MAX_MACHINE_ID;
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
    ).format(DateTimeFormatter.ofPattern(DateFormatConstants.DATE_TIME_WITH_MILLIS_WITHOUT_SEPARATOR));
  }
}
