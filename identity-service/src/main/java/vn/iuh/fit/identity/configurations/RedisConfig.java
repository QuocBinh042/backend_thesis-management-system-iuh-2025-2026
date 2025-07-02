package vn.iuh.fit.identity.configurations;

import lombok.Setter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.*;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RedisConfig.java
 * @date 6/6/2025 5:05 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Configuration
public class RedisConfig {
    @Bean
    public LettuceConnectionFactory redisConnectionFactory() {
        RedisStandaloneConfiguration redisConf = new RedisStandaloneConfiguration();
//        redisConf.setHostName("devoted-caiman-46884.upstash.io");
//        redisConf.setPort(6379);
//        redisConf.setPassword(RedisPassword.of("AbckAAIjcDEzYzc3NzkyZGU1NDY0MzA4ODg1MDk0MTRkZWRhMTQ2NnAxMA"));

        redisConf.setHostName("localhost");
        redisConf.setPort(6379);
        redisConf.setPassword(RedisPassword.of("eYVX7EwVmmxKPCDmwMtyKVge8oLd2t81"));
        redisConf.setDatabase(0);


        LettuceClientConfiguration clientConfig = LettuceClientConfiguration.builder()
//                .useSsl()
                .build();

        return new LettuceConnectionFactory(redisConf, clientConfig);
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }


//    @Bean
//    public ReactiveRedisTemplate<String, String> reactiveRedisTemplate(ReactiveRedisConnectionFactory factory) {
//        return new ReactiveRedisTemplate<>(factory, RedisSerializationContext.string());
//    }
}
