package cn.maiaimei.spring.quick.snowflake.config;

import static cn.maiaimei.common.core.constants.StringConstants.TRUE;
import static cn.maiaimei.spring.quick.snowflake.constants.SnowflakeIdGeneratorContants.APPLICATION_NAME;
import static cn.maiaimei.spring.quick.snowflake.constants.SnowflakeIdGeneratorContants.SNOWFLAKE_ID_GENERATOR_ENABLED;
import static cn.maiaimei.spring.quick.snowflake.constants.SnowflakeIdGeneratorContants.SNOWFLAKE_ID_GENERATOR_MODE;
import static cn.maiaimei.spring.quick.snowflake.constants.SnowflakeIdGeneratorContants.SNOWFLAKE_ID_GENERATOR_MODE_DATABASE;
import static cn.maiaimei.spring.quick.snowflake.constants.SnowflakeIdGeneratorContants.SNOWFLAKE_ID_GENERATOR_MODE_STATIC;
import cn.maiaimei.spring.quick.snowflake.manager.DatabaseSnowflakeIdManager;
import cn.maiaimei.spring.quick.snowflake.manager.StaticSnowflakeIdManager;
import cn.maiaimei.spring.quick.snowflake.properties.SnowflakeIdGeneratorProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Snowflake ID Generator Auto Configuration.
 */
@Slf4j
@Configuration
@EnableConfigurationProperties(SnowflakeIdGeneratorProperties.class)
@ConditionalOnProperty(name = SNOWFLAKE_ID_GENERATOR_ENABLED, havingValue = TRUE, matchIfMissing = true)
public class SnowflakeIdGeneratorAutoConfiguration {

  /**
   * Application name.
   */
  @Value(APPLICATION_NAME)
  private String applicationName;

  /**
   * Database Snowflake ID Manager.
   */
  @Bean
  @ConditionalOnMissingBean
  @ConditionalOnProperty(name = SNOWFLAKE_ID_GENERATOR_MODE, havingValue = SNOWFLAKE_ID_GENERATOR_MODE_DATABASE, matchIfMissing = true)
  @ConditionalOnClass(JdbcTemplate.class)
  public DatabaseSnowflakeIdManager databaseSnowflakeIdManager(
      JdbcTemplate jdbcTemplate,
      SnowflakeIdGeneratorProperties properties) {
    log.info("Configuring Snowflake ID Generator in DATABASE mode");
    return new DatabaseSnowflakeIdManager(jdbcTemplate, properties, applicationName);
  }

  /**
   * Static Snowflake ID Manager.
   */
  @Bean
  @ConditionalOnMissingBean
  @ConditionalOnProperty(name = SNOWFLAKE_ID_GENERATOR_MODE, havingValue = SNOWFLAKE_ID_GENERATOR_MODE_STATIC)
  public StaticSnowflakeIdManager staticSnowflakeIdManager(
      SnowflakeIdGeneratorProperties properties) {
    log.info("Configuring Snowflake ID Generator in STATIC mode");
    return new StaticSnowflakeIdManager(properties);
  }
}