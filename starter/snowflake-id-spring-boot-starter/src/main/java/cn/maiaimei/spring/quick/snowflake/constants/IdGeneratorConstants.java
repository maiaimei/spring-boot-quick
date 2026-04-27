package cn.maiaimei.spring.quick.snowflake.constants;

/**
 * Snowflake ID Generator constants.
 */
public interface IdGeneratorConstants {

    String APPLICATION_NAME = "${spring.application.name:unknown}";

    String PROP_SNOWFLAKE_DATACENTER_ID = "snowflake.datacenter-id";
    String PROP_SNOWFLAKE_WORKER_ID = "snowflake.worker-id";
    String ENV_SNOWFLAKE_DATACENTER_ID = "SNOWFLAKE_DATACENTER_ID";
    String ENV_SNOWFLAKE_WORKER_ID = "SNOWFLAKE_WORKER_ID";

    String SNOWFLAKE_ID_GENERATOR = "snowflake.id-generator";
    String SNOWFLAKE_ID_GENERATOR_ENABLED = "snowflake.id-generator.enabled";
    String SNOWFLAKE_ID_GENERATOR_MODE = "snowflake.id-generator.mode";
    String SNOWFLAKE_ID_GENERATOR_MODE_DATABASE = "database";
    String SNOWFLAKE_ID_GENERATOR_MODE_STATIC = "static";
}
