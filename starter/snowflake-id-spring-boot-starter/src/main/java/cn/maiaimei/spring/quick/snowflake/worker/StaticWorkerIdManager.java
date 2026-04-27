package cn.maiaimei.spring.quick.snowflake.worker;

import cn.maiaimei.spring.quick.snowflake.core.IdGenerator;
import cn.maiaimei.spring.quick.snowflake.properties.SnowflakeIdProperties;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

/**
 * Static Snowflake ID Manager.
 */
@Slf4j
public class StaticWorkerIdManager implements WorkerIdManager, ApplicationRunner {

    /**
     * Datacenter ID.
     */
    private final long datacenterId;

    /**
     * Worker ID.
     */
    private final long workerId;

    /**
     * Constructor for Static Snowflake ID Manager.
     *
     * @param properties Snowflake ID Generator properties
     */
    public StaticWorkerIdManager(SnowflakeIdProperties properties) {
        this.datacenterId = properties.getStaticConfig().getDatacenterId();
        this.workerId = properties.getStaticConfig().getWorkerId();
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
        IdGenerator.configure(datacenterId, workerId);
        log.info("Snowflake ID Manager initialized in STATIC mode: datacenterId={}, workerId={}",
                datacenterId, workerId);
    }

    @PreDestroy
    @Override
    public void release() {
        log.info("Static WorkerIdManager released");
    }
}