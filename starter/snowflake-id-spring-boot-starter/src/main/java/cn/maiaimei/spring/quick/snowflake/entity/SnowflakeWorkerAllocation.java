package cn.maiaimei.spring.quick.snowflake.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class SnowflakeWorkerAllocation {

  private Long id;
  private String applicationName;
  private String instanceId;
  private Integer datacenterId;
  private Integer workerId;
  private String status;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private LocalDateTime lastHeartbeat;
}