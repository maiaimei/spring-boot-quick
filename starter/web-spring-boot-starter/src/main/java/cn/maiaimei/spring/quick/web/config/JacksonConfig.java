package cn.maiaimei.spring.quick.web.config;

import cn.maiaimei.commons.constants.DateFormatConstants;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.ext.javatime.deser.LocalDateDeserializer;
import tools.jackson.databind.ext.javatime.deser.LocalDateTimeDeserializer;
import tools.jackson.databind.ext.javatime.deser.LocalTimeDeserializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateSerializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;
import tools.jackson.databind.ext.javatime.ser.LocalTimeSerializer;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.std.ToStringSerializer;

/**
 * Jackson 配置类
 */
@Configuration
public class JacksonConfig {

  /**
   * 创建 JsonMapperBuilderCustomizer
   *
   * @return JsonMapperBuilderCustomizer
   */
  @Bean
  public JsonMapperBuilderCustomizer jacksonCustomizer() {
    return builder -> {
      // 注册自定义模块
      builder.addModule(numberModule());
      builder.addModule(javaTimeModule());

      // 全局配置 - 日期时间处理
      builder.disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS);
      builder.disable(DateTimeFeature.WRITE_DURATIONS_AS_TIMESTAMPS);
      // 全局配置 - 忽略未知字段
      builder.disable(DeserializationFeature.FAIL_ON_IGNORED_PROPERTIES);

      // 全局配置 - 忽略 null 值
      builder.changeDefaultPropertyInclusion(incl ->
          incl.withValueInclusion(JsonInclude.Include.NON_NULL)
      );
    };
  }

  /**
   * 创建 JavaTimeModule 模块
   *
   * @return JavaTimeModule 模块
   */
  private SimpleModule javaTimeModule() {
    SimpleModule javaTimeModule = new SimpleModule();

    // LocalDateTime 序列化/反序列化配置
    DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(DateFormatConstants.UTC_DATE_TIME_WITH_MILLIS);
    javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(dateTimeFormatter));
    javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(dateTimeFormatter));

    // LocalDate 序列化/反序列化配置
    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(DateFormatConstants.DATE);
    javaTimeModule.addSerializer(LocalDate.class, new LocalDateSerializer(dateFormatter));
    javaTimeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(dateFormatter));

    // LocalTime 序列化/反序列化配置
    DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern(DateFormatConstants.TIME_ONLY);
    javaTimeModule.addSerializer(LocalTime.class, new LocalTimeSerializer(timeFormatter));
    javaTimeModule.addDeserializer(LocalTime.class, new LocalTimeDeserializer(timeFormatter));

    return javaTimeModule;
  }

  /**
   * 创建 NumberModule 模块
   *
   * @return NumberModule 模块
   */
  private SimpleModule numberModule() {
    SimpleModule simpleModule = new SimpleModule();

    // Long 转 String（序列化），避免前端精度丢失
    simpleModule.addSerializer(Long.class, ToStringSerializer.instance);
    simpleModule.addSerializer(Long.TYPE, ToStringSerializer.instance);

    // BigDecimal 转 String（序列化），保持精度
    simpleModule.addSerializer(BigDecimal.class, ToStringSerializer.instance);

    return simpleModule;
  }

}