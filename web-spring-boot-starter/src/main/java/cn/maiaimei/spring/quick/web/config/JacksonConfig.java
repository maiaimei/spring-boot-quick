package cn.maiaimei.spring.quick.web.config;

import cn.maiaimei.spring.quick.constants.DateFormatConstants;
import cn.maiaimei.spring.quick.constants.TimeZoneConstants;
import java.text.SimpleDateFormat;
import java.util.TimeZone;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.cfg.DateTimeFeature;

@Configuration
public class JacksonConfig {

  @Bean
  public JsonMapperBuilderCustomizer jacksonCustomizer() {
    return builder -> {
      builder.defaultTimeZone(TimeZone.getTimeZone(TimeZoneConstants.UTC));
      builder.defaultDateFormat(new SimpleDateFormat(DateFormatConstants.UTC_DATE_TIME_WITH_MILLIS));
      builder.disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS);
      builder.disable(DateTimeFeature.WRITE_DURATIONS_AS_TIMESTAMPS);
    };
  }
}