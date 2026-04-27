package cn.maiaimei.spring.quick.web.util;

import cn.maiaimei.spring.quick.web.config.JacksonConfig;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

@Slf4j
@SpringBootTest(classes = JsonUtilsTest.TestApplication.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class JsonUtilsTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testToJson() {
        User user = new User();
        user.setId(1L);
        user.setName("John Doe");
        user.setCreateTime(LocalDateTime.now());
        String json = JsonUtils.toJson(user);
        log.info("user json: {}", json);
    }

    @Test
    public void testFromJson() {
        String json = "{\"id\":1,\"name\":\"John Doe\"}";
        User user = JsonUtils.fromJson(json, User.class);
        log.info("user id: {}, name: {}", user.getId(), user.getName());
    }

    @Data
    private static class User {

        private Long id;
        private String name;
        private LocalDateTime createTime;
    }

    @SpringBootApplication
    @Import(JacksonConfig.class)
    static class TestApplication {

    }

}
