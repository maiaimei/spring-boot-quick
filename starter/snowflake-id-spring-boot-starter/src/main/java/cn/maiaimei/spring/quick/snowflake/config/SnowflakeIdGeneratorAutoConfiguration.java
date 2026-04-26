package cn.maiaimei.spring.quick.snowflake.config;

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

@Slf4j
@Configuration
@EnableConfigurationProperties(SnowflakeIdGeneratorProperties.class)
@ConditionalOnProperty(name = "snowflake.id-generator.enabled", havingValue = "true", matchIfMissing = true)
public class SnowflakeIdGeneratorAutoConfiguration {

  @Value("${spring.application.name:snowflake-service}")
  private String applicationName;

  @Bean
  @ConditionalOnMissingBean
  @ConditionalOnProperty(name = "snowflake.id-generator.mode", havingValue = "database", matchIfMissing = true)
  @ConditionalOnClass(JdbcTemplate.class)
  public DatabaseSnowflakeIdManager databaseSnowflakeIdManager(
      JdbcTemplate jdbcTemplate,
      SnowflakeIdGeneratorProperties properties) {
    log.info("Configuring Snowflake ID Generator in DATABASE mode");
    return new DatabaseSnowflakeIdManager(jdbcTemplate, properties, applicationName);
  }

  @Bean
  @ConditionalOnMissingBean
  @ConditionalOnProperty(name = "snowflake.id-generator.mode", havingValue = "static")
  public StaticSnowflakeIdManager staticSnowflakeIdManager(
      SnowflakeIdGeneratorProperties properties) {
    log.info("Configuring Snowflake ID Generator in STATIC mode");
    return new StaticSnowflakeIdManager(properties);
  }
}