package cn.maiaimei.spring.quick.snowflake.dialect;

import cn.maiaimei.spring.quick.snowflake.enums.DatabaseType;

public class SqlDialectFactory {

  public static SqlDialect getDialect(DatabaseType databaseType, String customSql) {
    return switch (databaseType) {
      case H2 -> new H2SqlDialect();
      case MYSQL -> new MySqlSqlDialect();
      case POSTGRESQL -> new PostgreSqlDialect();
      case ORACLE -> new OracleSqlDialect();
      case CUSTOM -> {
        if (customSql == null || customSql.trim().isEmpty()) {
          throw new IllegalArgumentException(
              "Custom SQL must be provided when using CUSTOM database type");
        }
        yield new CustomSqlDialect(customSql);
      }
      default -> throw new IllegalArgumentException("Unsupported database type: " + databaseType);
    };
  }

  public static SqlDialect getDialect(DatabaseType databaseType) {
    return getDialect(databaseType, null);
  }
}