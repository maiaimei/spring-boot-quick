package cn.maiaimei.spring.quick.snowflake.dialect;

public interface SqlDialect {

    String getCreateTableSql(String tableName);

    String findAvailableWorkerSql(String tableName);

    default String getTableName() {
        return "snowflake_worker_allocation";
    }
}