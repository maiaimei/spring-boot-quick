package cn.maiaimei.spring.quick.snowflake.dialect;

import cn.maiaimei.spring.quick.snowflake.enums.DatabaseType;

public class SqlDialectFactory {

    public static SqlDialect getDialect(DatabaseType databaseType, String customCreateTableSql,
                                        String customFindAvailableWorkerSql) {
        return switch (databaseType) {
            case H2 -> new H2Dialect();
            case MYSQL -> new MySqlDialect();
            case POSTGRESQL -> new PostgreSqlDialect();
            case ORACLE -> new OracleDialect();
            case CUSTOM -> new CustomDialect(customCreateTableSql, customFindAvailableWorkerSql);
            default -> throw new IllegalArgumentException("Unsupported database type: " + databaseType);
        };
    }

}