package cn.maiaimei.spring.quick.snowflake.autoconfigure.properties;

import cn.maiaimei.spring.quick.snowflake.enums.DatabaseType;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import static cn.maiaimei.spring.quick.snowflake.constants.IdGeneratorConstants.SNOWFLAKE_ID_GENERATOR;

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
     * ID Generator mode.
     */
    private Mode mode = Mode.DATABASE;

    /**
     * Database configuration.
     */
    private DatabaseConfig databaseConfig = new DatabaseConfig();

    /**
     * Static configuration.
     */
    private StaticConfig staticConfig = new StaticConfig();

    public enum Mode {
        DATABASE,
        STATIC
    }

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
         * Auto create table.
         */
        private boolean autoCreateTable = true;
    }

    @Data
    public static class StaticConfig {
        private long datacenterId = 0;
        private long workerId = 0;
    }

}