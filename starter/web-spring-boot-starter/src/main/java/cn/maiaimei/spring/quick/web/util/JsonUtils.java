package cn.maiaimei.spring.quick.web.util;

import java.util.List;
import java.util.Map;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * JSON工具类
 */
@Component
public class JsonUtils {

  /**
   * ObjectMapper对象
   */
  @Getter
  private static ObjectMapper objectMapper;

  /**
   * 将对象转换为JSON字符串
   *
   * @param obj 要转换的对象
   * @return JSON字符串
   */
  public static String toJson(Object obj) {
    return objectMapper.writeValueAsString(obj);
  }

  /**
   * 将对象转换为格式化的JSON字符串
   *
   * @param obj 要转换的对象
   * @return 格式化的JSON字符串
   */
  public static String toPrettyJson(Object obj) {
    return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
  }

  /**
   * 将JSON字符串转换为指定类型的对象
   *
   * @param json  JSON字符串
   * @param clazz 目标类型
   * @param <T>   泛型类型
   * @return 转换后的对象
   */
  public static <T> T fromJson(String json, Class<T> clazz) {
    return objectMapper.readValue(json, clazz);
  }

  /**
   * 将JSON字符串转换为指定类型引用的对象
   *
   * @param json         JSON字符串
   * @param valueTypeRef 类型引用
   * @param <T>          泛型类型
   * @return 转换后的对象
   */
  public static <T> T fromJson(String json, TypeReference<T> valueTypeRef) {
    return objectMapper.readValue(json, valueTypeRef);
  }

  /**
   * 将JSON字符串转换为List对象
   *
   * @param json  JSON字符串
   * @param clazz 列表中元素的类型
   * @param <T>   泛型类型
   * @return List对象
   */
  public static <T> List<T> fromJsonToList(String json, Class<T> clazz) {
    return objectMapper.readValue(json,
        objectMapper.getTypeFactory().constructCollectionType(List.class, clazz));
  }

  /**
   * 将JSON字符串转换为Map对象
   *
   * @param json JSON字符串
   * @return Map对象
   */
  public static Map<String, Object> fromJsonToMap(String json) {
    return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {
    });
  }

  /**
   * 验证JSON字符串是否有效
   *
   * @param json JSON字符串
   * @return 是否有效
   */
  public static boolean isValidJson(String json) {
    try {
      objectMapper.readTree(json);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * 将JSON字符串转换为JsonNode对象
   *
   * @param json JSON字符串
   * @return JsonNode对象
   */
  public static JsonNode readTree(String json) {
    return objectMapper.readTree(json);
  }

  /**
   * 设置ObjectMapper对象
   *
   * @param objectMapper ObjectMapper对象
   */
  @Autowired
  public void setObjectMapper(ObjectMapper objectMapper) {
    JsonUtils.objectMapper = objectMapper;
  }

}