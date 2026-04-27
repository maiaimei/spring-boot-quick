package cn.maiaimei.spring.quick.web.config;

import cn.maiaimei.common.core.constants.DateFormatConstants;
import com.fasterxml.jackson.annotation.JsonInclude;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Jackson configuration class
 */
@Configuration
public class JacksonConfig {

    /**
     * Create JsonMapperBuilderCustomizer
     *
     * @return JsonMapperBuilderCustomizer
     */
    @Bean
    public JsonMapperBuilderCustomizer jacksonCustomizer() {
        return builder -> {
            // Register custom modules
            builder.addModule(numberModule());
            builder.addModule(javaTimeModule());

            // Global configuration - date/time handling
            builder.disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS);
            builder.disable(DateTimeFeature.WRITE_DURATIONS_AS_TIMESTAMPS);
            // Global configuration - ignore unknown properties
            builder.disable(DeserializationFeature.FAIL_ON_IGNORED_PROPERTIES);

            // Global configuration - ignore null values
            builder.changeDefaultPropertyInclusion(incl ->
                    incl.withValueInclusion(JsonInclude.Include.NON_NULL)
            );
        };
    }

    /**
     * Create JavaTimeModule module
     *
     * @return JavaTimeModule module
     */
    private SimpleModule javaTimeModule() {
        SimpleModule javaTimeModule = new SimpleModule();

        // LocalDateTime serialization/deserialization configuration
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(
                DateFormatConstants.UTC_DATE_TIME_WITH_MILLIS);
        javaTimeModule.addSerializer(LocalDateTime.class,
                new LocalDateTimeSerializer(dateTimeFormatter));
        javaTimeModule.addDeserializer(LocalDateTime.class,
                new LocalDateTimeDeserializer(dateTimeFormatter));

        // LocalDate serialization/deserialization configuration
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(DateFormatConstants.DATE);
        javaTimeModule.addSerializer(LocalDate.class, new LocalDateSerializer(dateFormatter));
        javaTimeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(dateFormatter));

        // LocalTime serialization/deserialization configuration
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern(DateFormatConstants.TIME_ONLY);
        javaTimeModule.addSerializer(LocalTime.class, new LocalTimeSerializer(timeFormatter));
        javaTimeModule.addDeserializer(LocalTime.class, new LocalTimeDeserializer(timeFormatter));

        return javaTimeModule;
    }

    /**
     * Create NumberModule module
     *
     * @return NumberModule module
     */
    private SimpleModule numberModule() {
        SimpleModule simpleModule = new SimpleModule();

        // Long to String (serialization) to avoid precision loss in frontend
        simpleModule.addSerializer(Long.class, ToStringSerializer.instance);
        simpleModule.addSerializer(Long.TYPE, ToStringSerializer.instance);

        // BigDecimal to String (serialization) to maintain precision
        simpleModule.addSerializer(BigDecimal.class, ToStringSerializer.instance);

        return simpleModule;
    }

}