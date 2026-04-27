package cn.maiaimei.spring.quick.snowflake.dialect;

public class MySqlDialect implements SqlDialect {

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

    @Override
    public String findAvailableWorkerSql(String tableName) {
        return """
                SELECT dc.id as datacenter_id, w.worker_id
                FROM (SELECT 0 as id UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4
                      UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9
                      UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14
                      UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19
                      UNION SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24
                      UNION SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29
                      UNION SELECT 30 UNION SELECT 31) dc
                CROSS JOIN (SELECT 0 as worker_id UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4
                           UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9
                           UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14
                           UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19
                           UNION SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24
                           UNION SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29
                           UNION SELECT 30 UNION SELECT 31) w
                WHERE NOT EXISTS (
                    SELECT 1 FROM %s swa
                    WHERE swa.datacenter_id = dc.id
                    AND swa.worker_id = w.worker_id
                    AND swa.status = 'ACTIVE'
                )
                ORDER BY dc.id, w.worker_id
                LIMIT 1
                """.formatted(tableName);
    }
}