package cn.maiaimei.spring.quick.snowflake.properties;

import cn.maiaimei.spring.quick.snowflake.enums.IDGeneratorMode;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import static cn.maiaimei.spring.quick.snowflake.constants.IdGeneratorConstants.SNOWFLAKE_ID_GENERATOR;

/**
 * Snowflake ID Generator properties.
 */
@Data
@ConfigurationProperties(prefix = SNOWFLAKE_ID_GENERATOR)
public class SnowflakeIdProperties {

    /**
     * Enable Snowflake ID Generator.
     */
    private boolean enabled = true;

    /**
     * ID Generator mode.
     */
    private IDGeneratorMode mode = IDGeneratorMode.DATABASE;

    /**
     * Database configuration.
     */
    private DatabaseConfigProperties databaseConfig = new DatabaseConfigProperties();

    /**
     * Static configuration.
     */
    private StaticConfigProperties staticConfig = new StaticConfigProperties();

}