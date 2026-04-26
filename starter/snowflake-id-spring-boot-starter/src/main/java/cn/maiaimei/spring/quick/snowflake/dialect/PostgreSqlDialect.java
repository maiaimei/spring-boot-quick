package cn.maiaimei.spring.quick.snowflake.dialect;

public class PostgreSqlDialect implements SqlDialect {

  @Override
  public String getCreateTableSql(String tableName) {
    return """
        CREATE TABLE IF NOT EXISTS %s (
            id BIGSERIAL PRIMARY KEY,
            application_name VARCHAR(100) NOT NULL,
            instance_id VARCHAR(100) NOT NULL UNIQUE,
            datacenter_id INT NOT NULL,
            worker_id INT NOT NULL,
            status VARCHAR(20) DEFAULT 'ACTIVE',
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            last_heartbeat TIMESTAMP
        )
        """.formatted(tableName) +
        String.format("""
            ;
            DO $$ BEGIN
                IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE tablename = '%s' AND indexname = 'uk_dc_worker') THEN
                    ALTER TABLE %s ADD CONSTRAINT uk_dc_worker UNIQUE (datacenter_id, worker_id);
                END IF;
            END $$;
            
            DO $$ BEGIN
                IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE tablename = '%s' AND indexname = 'idx_status') THEN
                    CREATE INDEX idx_status ON %s (status);
                END IF;
            END $$;
            
            DO $$ BEGIN
                IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE tablename = '%s' AND indexname = 'idx_heartbeat') THEN
                    CREATE INDEX idx_heartbeat ON %s (last_heartbeat);
                END IF;
            END $$;
            """, tableName, tableName, tableName, tableName, tableName, tableName);
  }
}