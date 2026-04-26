package cn.maiaimei.spring.quick.snowflake.dialect;

public class MySqlSqlDialect implements SqlDialect {

  @Override
  public String getCreateTableSql(String tableName) {
    return """
        CREATE TABLE IF NOT EXISTS %s (
            id BIGINT AUTO_INCREMENT PRIMARY KEY,
            application_name VARCHAR(100) NOT NULL,
            instance_id VARCHAR(100) NOT NULL UNIQUE,
            datacenter_id INT NOT NULL,
            worker_id INT NOT NULL,
            status VARCHAR(20) DEFAULT 'ACTIVE',
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            last_heartbeat TIMESTAMP,
            UNIQUE KEY uk_dc_worker (datacenter_id, worker_id),
            INDEX idx_status (status),
            INDEX idx_heartbeat (last_heartbeat)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Snowflake worker allocation table'
        """.formatted(tableName);
  }
}