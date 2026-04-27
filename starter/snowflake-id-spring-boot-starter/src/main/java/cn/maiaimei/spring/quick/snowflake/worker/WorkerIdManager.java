package cn.maiaimei.spring.quick.snowflake.worker;

/**
 * A manager that is responsible for initializing and releasing datacenter ID and worker ID.
 */
public interface WorkerIdManager {

    /**
     * Initialize datacenter ID and worker ID.
     */
    void initialize();

    /**
     * Release datacenter ID and worker ID.
     */
    void release();
}
