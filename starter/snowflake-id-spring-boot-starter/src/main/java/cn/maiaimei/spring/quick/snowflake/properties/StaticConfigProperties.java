package cn.maiaimei.spring.quick.snowflake.properties;

import lombok.Data;

@Data
public class StaticConfigProperties {

    /**
     * Datacenter ID.
     */
    private long datacenterId = 0;

    /**
     * Worker ID.
     */
    private long workerId = 0;
}
