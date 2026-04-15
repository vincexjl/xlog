package com.blog.xlog.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

/**
 * Jackson 序列化配置
 * 配置 LocalDateTime 等 Java 8 时间类型的序列化和反序列化
 * 
 * @author XLog
 * @since 1.0.0
 */
@Configuration
public class JacksonConfig {

    /**
     * 配置 ObjectMapper
     * 注册 JavaTimeModule 以支持 Java 8 时间 API（LocalDateTime、LocalDate 等）
     * 
     * @return 配置好的 ObjectMapper 实例
     */
    @Bean
    public ObjectMapper objectMapper() {
        // 创建 JavaTimeModule 模块，用于处理 Java 8 时间类型
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        
        // 使用 Jackson2ObjectMapperBuilder 构建 ObjectMapper
        return Jackson2ObjectMapperBuilder.json()
                .modules(javaTimeModule)  // 注册 JavaTimeModule
                .featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)  // 禁用时间戳格式，使用字符串格式
                .build();
    }
}
