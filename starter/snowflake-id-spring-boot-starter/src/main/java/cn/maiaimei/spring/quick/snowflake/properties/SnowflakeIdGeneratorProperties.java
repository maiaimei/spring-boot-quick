package cn.maiaimei.spring.quick.snowflake.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "snowflake.id-generator")
public class SnowflakeIdGeneratorProperties {

  private boolean enabled = true;

  private Mode mode = Mode.DATABASE;

  private DatabaseConfig database = new DatabaseConfig();

  private StaticConfig staticConfig = new StaticConfig();

  public enum Mode {
    DATABASE,
    STATIC
  }

  @Data
  public static class DatabaseConfig {

    private String tableName = "snowflake_worker_allocation";
    private long heartbeatIntervalMs = 30000;
    private long staleThresholdMs = 90000;
    private boolean autoCreateTable = true;
  }

  @Data
  public static class StaticConfig {

    private long datacenterId = 0;
    private long workerId = 0;
  }
}