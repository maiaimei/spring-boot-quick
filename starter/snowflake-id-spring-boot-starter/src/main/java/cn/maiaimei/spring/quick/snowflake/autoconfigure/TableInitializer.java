package cn.maiaimei.spring.quick.snowflake.autoconfigure;

import cn.maiaimei.common.core.exception.SystemException;
import cn.maiaimei.spring.quick.snowflake.dialect.SqlDialect;
import cn.maiaimei.spring.quick.snowflake.dialect.SqlDialectFactory;
import cn.maiaimei.spring.quick.snowflake.enums.DatabaseType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Table initializer for Snowflake ID Manager.
 */
@Slf4j
public class TableInitializer {

    /**
     * JdbcTemplate.
     */
    private final JdbcTemplate jdbcTemplate;

    /**
     * Table name.
     */
    private final String tableName;

    /**
     * Database type.
     */
    private final DatabaseType databaseType;

    /**
     * Custom create table SQL.
     */
    private final String customCreateTableSql;

    private final String customFindAvailableWorkerSql;

    /**
     * Constructor for Table Initializer.
     *
     * @param jdbcTemplate         JdbcTemplate
     * @param tableName            Table name
     * @param databaseType         Database type
     * @param customCreateTableSql Custom create table SQL
     */
    public TableInitializer(JdbcTemplate jdbcTemplate, String tableName,
                            DatabaseType databaseType, String customCreateTableSql, String customFindAvailableWorkerSql) {
        this.jdbcTemplate = jdbcTemplate;
        this.tableName = tableName;
        this.databaseType = databaseType;
        this.customCreateTableSql = customCreateTableSql;
        this.customFindAvailableWorkerSql = customFindAvailableWorkerSql;
    }

    /**
     * Initialize snowflake worker allocation table.
     */
    public void initialize() {
        try {
            SqlDialect dialect = SqlDialectFactory.getDialect(databaseType, customCreateTableSql,
                    customFindAvailableWorkerSql);
            String sql = dialect.getCreateTableSql(tableName);

            log.info("Initializing snowflake worker allocation table with {} dialect", databaseType);
            log.debug("Create table SQL: {}", sql);

            jdbcTemplate.execute(sql);

            log.info("Snowflake worker allocation table initialized successfully: {} (type: {})",
                    tableName, databaseType);
        } catch (Exception e) {
            log.error("Failed to initialize snowflake worker allocation table for database type: {}",
                    databaseType, e);
            throw new SystemException("Failed to initialize database table for " + databaseType, e);
        }
    }
}