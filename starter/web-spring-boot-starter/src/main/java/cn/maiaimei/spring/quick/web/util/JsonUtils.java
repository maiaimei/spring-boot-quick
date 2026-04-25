package cn.maiaimei.spring.quick.web.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class JsonUtils {

  private static ObjectMapper objectMapper;

  @Autowired
  public void setObjectMapper(ObjectMapper objectMapper) {
    JsonUtils.objectMapper = objectMapper;
  }

  public static String toJson(Object obj) {
    return objectMapper.writeValueAsString(obj);
  }

  public static <T> T fromJson(String json, Class<T> clazz) {
    return objectMapper.readValue(json, clazz);
  }
}