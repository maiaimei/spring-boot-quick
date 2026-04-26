package cn.maiaimei.spring.quick.snowflake.manager;

import cn.maiaimei.spring.quick.snowflake.properties.SnowflakeIdGeneratorProperties;
import cn.maiaimei.spring.quick.snowflake.util.IdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

/**
 * Static Snowflake ID Manager.
 */
@Slf4j
public class StaticSnowflakeIdManager implements ApplicationRunner {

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
  public StaticSnowflakeIdManager(SnowflakeIdGeneratorProperties properties) {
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
    IdGenerator.configure(datacenterId, workerId);
    log.info("Snowflake ID Manager initialized in STATIC mode: datacenterId={}, workerId={}",
        datacenterId, workerId);
  }

}