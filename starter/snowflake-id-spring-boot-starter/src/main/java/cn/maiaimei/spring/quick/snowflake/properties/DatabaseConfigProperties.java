package cn.maiaimei.spring.quick.snowflake.properties;

import cn.maiaimei.spring.quick.snowflake.enums.DatabaseType;
import lombok.Data;

@Data
public class DatabaseConfigProperties {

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
