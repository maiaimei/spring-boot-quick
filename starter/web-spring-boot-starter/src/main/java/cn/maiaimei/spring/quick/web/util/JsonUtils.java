package cn.maiaimei.spring.quick.web.util;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

/**
 * JSON utility class
 */
@Component
public class JsonUtils {

    /**
     * ObjectMapper instance
     */
    @Getter
    private static ObjectMapper objectMapper;

    /**
     * Convert object to JSON string
     *
     * @param obj object to convert
     * @return JSON string
     */
    public static String toJson(Object obj) {
        return objectMapper.writeValueAsString(obj);
    }

    /**
     * Convert object to formatted JSON string
     *
     * @param obj object to convert
     * @return formatted JSON string
     */
    public static String toPrettyJson(Object obj) {
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
    }

    /**
     * Convert JSON string to object of specified type
     *
     * @param json  JSON string
     * @param clazz target type
     * @param <T>   generic type
     * @return converted object
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        return objectMapper.readValue(json, clazz);
    }

    /**
     * Convert JSON string to object of specified type reference
     *
     * @param json         JSON string
     * @param valueTypeRef type reference
     * @param <T>          generic type
     * @return converted object
     */
    public static <T> T fromJson(String json, TypeReference<T> valueTypeRef) {
        return objectMapper.readValue(json, valueTypeRef);
    }

    /**
     * Convert JSON string to List object
     *
     * @param json  JSON string
     * @param clazz element type in the list
     * @param <T>   generic type
     * @return List object
     */
    public static <T> List<T> fromJsonToList(String json, Class<T> clazz) {
        return objectMapper.readValue(json,
                objectMapper.getTypeFactory().constructCollectionType(List.class, clazz));
    }

    /**
     * Convert JSON string to Map object
     *
     * @param json JSON string
     * @return Map object
     */
    public static Map<String, Object> fromJsonToMap(String json) {
        return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {
        });
    }

    /**
     * Validate if JSON string is valid
     *
     * @param json JSON string
     * @return whether valid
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
     * Convert JSON string to JsonNode object
     *
     * @param json JSON string
     * @return JsonNode object
     */
    public static JsonNode readTree(String json) {
        return objectMapper.readTree(json);
    }

    /**
     * Set ObjectMapper instance
     *
     * @param objectMapper ObjectMapper instance
     */
    @Autowired
    public void setObjectMapper(ObjectMapper objectMapper) {
        JsonUtils.objectMapper = objectMapper;
    }

}