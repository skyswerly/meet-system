package com.sky.meet.config;

import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Jackson 序列化配置
 * <p>
 * 全局将 {@link Long} 类型序列化为字符串，解决前端 JavaScript
 * 对大整数（雪花 ID 19 位）的精度丢失问题。
 * <p>
 * 注意：仅影响 {@code Long}（包装类型），不影响 {@code long}（原始类型）。
 */
@Configuration
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer longToStringCustomizer() {
        return builder -> builder.serializerByType(Long.class, ToStringSerializer.instance);
    }
}
