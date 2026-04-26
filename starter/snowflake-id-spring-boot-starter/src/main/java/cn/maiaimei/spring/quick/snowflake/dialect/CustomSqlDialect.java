package cn.maiaimei.spring.quick.snowflake.dialect;

public class CustomSqlDialect implements SqlDialect {

  private final String createTableSql;

  public CustomSqlDialect(String createTableSql) {
    if (createTableSql == null || createTableSql.trim().isEmpty()) {
      throw new IllegalArgumentException("Custom SQL cannot be null or empty");
    }
    this.createTableSql = createTableSql;
  }

  @Override
  public String getCreateTableSql(String tableName) {
    return createTableSql.contains("%s") ?
        createTableSql.formatted(tableName) :
        createTableSql;
  }
}