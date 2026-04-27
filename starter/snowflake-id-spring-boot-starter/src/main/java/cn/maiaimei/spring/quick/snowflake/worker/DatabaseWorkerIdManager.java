package cn.maiaimei.spring.quick.snowflake.worker;

import cn.maiaimei.common.core.exception.SystemException;
import cn.maiaimei.spring.quick.snowflake.autoconfigure.TableInitializer;
import cn.maiaimei.spring.quick.snowflake.autoconfigure.properties.SnowflakeIdGeneratorProperties;
import cn.maiaimei.spring.quick.snowflake.core.IdGenerator;
import cn.maiaimei.spring.quick.snowflake.dialect.SqlDialect;
import cn.maiaimei.spring.quick.snowflake.dialect.SqlDialectFactory;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Database Snowflake ID Manager.
 */
@Slf4j
public class DatabaseWorkerIdManager implements WorkerIdManager, ApplicationRunner {

    /**
     * JdbcTemplate.
     */
    private final JdbcTemplate jdbcTemplate;

    /**
     * Snowflake ID Generator properties.
     */
    private final SnowflakeIdGeneratorProperties properties;

    /**
     * Application name.
     */
    private final String applicationName;

    /**
     * Instance ID.
     */
    private final String instanceId;

    /**
     * SqlDialect.
     */
    private final SqlDialect sqlDialect;

    /**
     * Datacenter ID.
     */
    private volatile Long datacenterId;

    /**
     * Worker ID.
     */
    private volatile Long workerId;

    /**
     * Constructor for Database Snowflake ID Manager.
     *
     * @param jdbcTemplate    JdbcTemplate
     * @param properties      Snowflake ID Generator properties
     * @param applicationName Application name
     */
    public DatabaseWorkerIdManager(
            JdbcTemplate jdbcTemplate,
            SnowflakeIdGeneratorProperties properties,
            String applicationName) {
        this.jdbcTemplate = jdbcTemplate;
        this.properties = properties;
        this.applicationName = applicationName;
        this.instanceId = UUID.randomUUID().toString();
        this.sqlDialect = SqlDialectFactory.getDialect(
                properties.getDatabaseConfig().getDatabaseType(),
                properties.getDatabaseConfig().getCustomCreateTableSql(),
                properties.getDatabaseConfig().getCustomFindAvailableWorkerSql());
    }

    /**
     * Initialize Snowflake ID Manager.
     *
     * @param args Application arguments
     */
    @Override
    public void run(ApplicationArguments args) {
        initialize();
    }

    @Override
    public void initialize() {
        initializeTable();
        allocateWorkerIds();
        IdGenerator.configure(datacenterId, workerId);
        log.info("Snowflake ID Manager initialized: datacenterId={}, workerId={}, instanceId={}",
                datacenterId, workerId, instanceId);
    }

    @PreDestroy
    @Override
    public void release() {
        try {
            String sql = String.format(
                    "UPDATE %s SET status = 'RELEASED' WHERE instance_id = ?",
                    properties.getDatabaseConfig().getTableName()
            );
            jdbcTemplate.update(sql, instanceId);
            log.info("Released worker IDs: datacenterId={}, workerId={}", datacenterId, workerId);
        } catch (Exception e) {
            log.error("Failed to release worker IDs", e);
        }
    }

    /**
     * Initialize snowflake worker allocation table.
     */
    private void initializeTable() {
        if (properties.getDatabaseConfig().isAutoCreateTable()) {
            TableInitializer initializer = new TableInitializer(
                    jdbcTemplate,
                    properties.getDatabaseConfig().getTableName(),
                    properties.getDatabaseConfig().getDatabaseType(),
                    properties.getDatabaseConfig().getCustomCreateTableSql(),
                    properties.getDatabaseConfig().getCustomFindAvailableWorkerSql()
            );
            initializer.initialize();
        }
    }

    /**
     * Allocate worker IDs.
     */
    private void allocateWorkerIds() {
        try {
            String selectSql = String.format(
                    "SELECT datacenter_id, worker_id FROM %s WHERE application_name = ? AND instance_id = ? AND status = 'ACTIVE'",
                    properties.getDatabaseConfig().getTableName()
            );

            Map<String, Object> result = jdbcTemplate.queryForMap(selectSql, applicationName, instanceId);

            if (!result.isEmpty()) {
                this.datacenterId = ((Number) Objects.requireNonNull(
                        result.get("datacenter_id"))).longValue();
                this.workerId = ((Number) Objects.requireNonNull(result.get("worker_id"))).longValue();
                updateHeartbeat();
                log.info("Reused existing worker allocation");
            } else {
                allocateNewWorkerIds();
            }
        } catch (Exception e) {
            throw new SystemException("Failed to allocate worker IDs", e);
        }
    }

    /**
     * Allocate new worker IDs.
     */
    private void allocateNewWorkerIds() {
        try {
            String querySql = sqlDialect.findAvailableWorkerSql(
                    properties.getDatabaseConfig().getTableName());
            var result = jdbcTemplate.queryForMap(querySql);
            this.datacenterId = ((Number) Objects.requireNonNull(
                    result.get("datacenter_id"))).longValue();
            this.workerId = ((Number) Objects.requireNonNull(result.get("worker_id"))).longValue();

            String insertSql = String.format(
                    "INSERT INTO %s (application_name, instance_id, datacenter_id, worker_id, status, last_heartbeat) VALUES (?, ?, ?, ?, 'ACTIVE', ?)",
                    properties.getDatabaseConfig().getTableName()
            );
            jdbcTemplate.update(insertSql, applicationName, instanceId,
                    datacenterId, workerId, LocalDateTime.now());

            log.info("Allocated new worker IDs: datacenterId={}, workerId={}", datacenterId, workerId);
        } catch (Exception e) {
            throw new SystemException("No available worker IDs in database", e);
        }
    }

    /**
     * Update heartbeat.
     */
    private void updateHeartbeat() {
        String sql = String.format(
                "UPDATE %s SET last_heartbeat = ? WHERE instance_id = ?",
                properties.getDatabaseConfig().getTableName()
        );
        jdbcTemplate.update(sql, LocalDateTime.now(), instanceId);
    }

}