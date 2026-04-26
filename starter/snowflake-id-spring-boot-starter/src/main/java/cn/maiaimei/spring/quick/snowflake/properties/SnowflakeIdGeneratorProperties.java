package cn.maiaimei.spring.quick.snowflake.properties;

import static cn.maiaimei.spring.quick.snowflake.constants.SnowflakeIdGeneratorContants.SNOWFLAKE_ID_GENERATOR;
import cn.maiaimei.spring.quick.snowflake.enums.DatabaseType;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Snowflake ID Generator properties.
 */
@Data
@ConfigurationProperties(prefix = SNOWFLAKE_ID_GENERATOR)
public class SnowflakeIdGeneratorProperties {

  /**
   * Enable Snowflake ID Generator.
   */
  private boolean enabled = true;

  /**
   * Snowflake ID Generator mode.
   */
  private Mode mode = Mode.DATABASE;

  /**
   * Database configuration.
   */
  private DatabaseConfig database = new DatabaseConfig();

  /**
   * Static configuration.
   */
  private StaticConfig staticConfig = new StaticConfig();

  /**
   * Snowflake ID Generator mode.
   */
  public enum Mode {
    DATABASE,
    STATIC
  }

  /**
   * Database configuration.
   */
  @Data
  public static class DatabaseConfig {

    /**
     * Database table name.
     */
    private String tableName = "snowflake_worker_allocation";

    /**
     * Database type.
     */
    private DatabaseType databaseType = DatabaseType.MYSQL;

    /**
     * Custom SQL for creating table.
     */
    private String customCreateTableSql;

    /**
     * Custom SQL for finding available worker.
     */
    private String customFindAvailableWorkerSql;

    /**
     * Heartbeat interval in milliseconds.
     */
    private long heartbeatIntervalMs = 30000;

    /**
     * Stale threshold in milliseconds.
     */
    private long staleThresholdMs = 90000;

    /**
     * Auto create table.
     */
    private boolean autoCreateTable = true;
  }

  /**
   * Static configuration.
   */
  @Data
  public static class StaticConfig {

    /**
     * Datacenter ID.
     */
    private long datacenterId = 0;

    /**
     * Worker ID.
     */
    private long workerId = 0;
  }
}