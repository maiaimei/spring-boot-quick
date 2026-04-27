package cn.maiaimei.spring.quick.web.util;

import cn.maiaimei.common.core.constants.DateFormatConstants;
import cn.maiaimei.common.core.exception.SystemException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Utility class for generating unique IDs based on timestamp and sequence.
 * <p>
 * ID format: yyyyMMddHHmmssSSS + 5-digit sequence (e.g., 20240101120000000 + 00001)
 */
public final class IdGenerator {

    /**
     * Maximum value for the sequence counter.
     */
    private static final int SEQUENCE_MAX = 99999;

    /**
     * Format string for the sequence number (5 digits with leading zeros).
     */
    private static final String SEQUENCE_FORMAT = "%05d";

    /**
     * Date time formatter for formatting timestamps.
     */
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(
            DateFormatConstants.DATE_TIME_WITH_MILLIS_WITHOUT_SEPARATOR);

    /**
     * Atomic counter for generating sequential numbers.
     */
    private static final AtomicInteger ATOMIC_INTEGER = new AtomicInteger(0);

    /**
     * Last timestamp when ID was generated
     */
    private static volatile long lastTimestamp = -1;

    /**
     * Private constructor to prevent instantiation.
     */
    private IdGenerator() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Generates a unique ID.
     *
     * @return unique ID as BigDecimal
     */
    public static BigDecimal nextId() {
        long currentTimestamp = System.currentTimeMillis();

        synchronized (IdGenerator.class) {
            // Clock rollback detection
            if (currentTimestamp < lastTimestamp) {
                throw new SystemException("Clock moved backwards. Refusing to generate ID for "
                        + (lastTimestamp - currentTimestamp) + " milliseconds");
            }

            if (currentTimestamp == lastTimestamp) {
                // Increment within the same millisecond
                int currentSequence = ATOMIC_INTEGER.incrementAndGet();
                if (currentSequence > SEQUENCE_MAX) {
                    // Sequence exhausted, waiting for the next millisecond
                    while (System.currentTimeMillis() <= lastTimestamp) {
                        Thread.yield();
                    }
                    currentTimestamp = System.currentTimeMillis();
                    ATOMIC_INTEGER.set(0);
                    lastTimestamp = currentTimestamp;
                }
            } else {
                // Timestamp changed, resetting the sequence number
                ATOMIC_INTEGER.set(0);
                lastTimestamp = currentTimestamp;
            }

            String timestamp = LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(currentTimestamp),
                    ZoneId.systemDefault()
            ).format(DATE_TIME_FORMATTER);

            int sequence = ATOMIC_INTEGER.get();
            String sequenceStr = String.format(SEQUENCE_FORMAT, sequence);

            return new BigDecimal(timestamp + sequenceStr);
        }
    }
}