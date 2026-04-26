package cn.maiaimei.spring.quick.snowflake.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;

@Slf4j
public class TableInitializer {

  private static final String CREATE_TABLE_SQL = """
      CREATE TABLE IF NOT EXISTS %s (
          id BIGINT PRIMARY KEY AUTO_INCREMENT,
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
      )
      """;

  private final JdbcTemplate jdbcTemplate;
  private final String tableName;

  public TableInitializer(JdbcTemplate jdbcTemplate, String tableName) {
    this.jdbcTemplate = jdbcTemplate;
    this.tableName = tableName;
  }

  public void initialize() {
    try {
      String sql = String.format(CREATE_TABLE_SQL, tableName);
      jdbcTemplate.execute(sql);
      log.info("Snowflake worker allocation table initialized: {}", tableName);
    } catch (Exception e) {
      log.error("Failed to initialize snowflake worker allocation table", e);
      throw new RuntimeException("Failed to initialize database table", e);
    }
  }
}