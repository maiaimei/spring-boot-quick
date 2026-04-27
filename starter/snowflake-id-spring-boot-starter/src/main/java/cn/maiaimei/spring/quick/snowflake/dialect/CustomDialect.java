package cn.maiaimei.spring.quick.snowflake.dialect;

public class CustomDialect implements SqlDialect {

    private final String customCreateTableSql;
    private final String customFindAvailableWorkerSql;

    public CustomDialect(String customCreateTableSql, String customFindAvailableWorkerSql) {
        this.customCreateTableSql = customCreateTableSql;
        this.customFindAvailableWorkerSql = customFindAvailableWorkerSql;
    }

    @Override
    public String getCreateTableSql(String tableName) {
        if (customCreateTableSql == null || customCreateTableSql.trim().isEmpty()) {
            throw new IllegalArgumentException("Custom create table SQL must be provided");
        }
        return customCreateTableSql;
    }

    @Override
    public String findAvailableWorkerSql(String tableName) {
        if (customFindAvailableWorkerSql == null || customFindAvailableWorkerSql.trim().isEmpty()) {
            throw new UnsupportedOperationException(
                    "Custom find available worker SQL is not provided. " +
                            "Please provide it in constructor or use STATIC mode.");
        }
        return customFindAvailableWorkerSql;
    }
}
