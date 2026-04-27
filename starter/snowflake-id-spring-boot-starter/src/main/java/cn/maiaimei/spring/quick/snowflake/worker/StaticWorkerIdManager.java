package cn.maiaimei.spring.quick.snowflake.worker;

import cn.maiaimei.spring.quick.snowflake.autoconfigure.properties.SnowflakeIdGeneratorProperties;
import cn.maiaimei.spring.quick.snowflake.core.IdGenerator;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

/**
 * Static manger that directly uses configured datacenter ID and worker ID without any dynamic allocation or coordination.
 */
@Slf4j
public class StaticWorkerIdManager implements WorkerIdManager, ApplicationRunner {

    /**
     * Snowflake ID Generator properties.
     */
    private final SnowflakeIdGeneratorProperties properties;

    /**
     * Constructor for Static Snowflake ID Manager.
     *
     * @param properties Snowflake ID Generator properties
     */
    public StaticWorkerIdManager(SnowflakeIdGeneratorProperties properties) {
        this.properties = properties;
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
        log.info("Initializing Static WorkerIdManager...");
        final long datacenterId = properties.getStaticConfig().getDatacenterId();
        final long workerId = properties.getStaticConfig().getWorkerId();
        IdGenerator.configure(datacenterId, workerId);
        log.info("Snowflake ID Generator configured: {}", IdGenerator.getConfigInfo());
    }

    @PreDestroy
    @Override
    public void release() {
        log.info("Releasing Static WorkerIdManager...");
    }
}