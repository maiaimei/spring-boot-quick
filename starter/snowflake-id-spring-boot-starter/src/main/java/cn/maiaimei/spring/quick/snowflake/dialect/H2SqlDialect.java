package cn.maiaimei.spring.quick.snowflake.dialect;

public class H2SqlDialect implements SqlDialect {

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
            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            last_heartbeat TIMESTAMP,
            CONSTRAINT uk_dc_worker UNIQUE (datacenter_id, worker_id)
        )
        """.formatted(tableName);
  }
}