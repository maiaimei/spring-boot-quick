package cn.maiaimei.spring.quick.snowflake.dialect;

import cn.maiaimei.spring.quick.snowflake.enums.DatabaseType;

public class SqlDialectFactory {

  public static SqlDialect getDialect(DatabaseType databaseType, String customCreateTableSql,
      String customFindAvailableWorkerSql) {
    return switch (databaseType) {
      case H2 -> new H2SqlDialect();
      case MYSQL -> new MySqlSqlDialect();
      case POSTGRESQL -> new PostgreSqlDialect();
      case ORACLE -> new OracleSqlDialect();
      case CUSTOM -> new CustomSqlDialect(customCreateTableSql, customFindAvailableWorkerSql);
      default -> throw new IllegalArgumentException("Unsupported database type: " + databaseType);
    };
  }

}