package com.roger.blogspring.config;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import javax.annotation.PostConstruct;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Duration;

@Configuration
@PropertySource("classpath:redis.properties")
public class RedisConfig {

    @Autowired
    private Environment environment;
    @Value("${redis.host}")
    private String redisHost;
    @Value("${redis.port}")
    private int redisPort;
    @Value("${redis.password}")
    private String redisPassword;
    @Value("${redis.database}")
    private int redisDatabase;
    @Value("${redis.timeout}")
    private int redisTimeout;

    public RedisConfig() {
        System.out.println("=== RedisConfig 构造函数被调用 ===");
    }
    @PostConstruct
    public void init() {
        System.out.println("=== RedisConfig @PostConstruct init() 方法被调用 ===");
        System.out.println("RedisConfig.environment :" + (environment!=null));
        if(environment!=null) {
            System.out.println("RedisConfig.environment.getProperty(\"redis.host\") :" + environment.getProperty("redis.host","default value"));
        }

    }
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {

        // 创建独立配置
        RedisStandaloneConfiguration standaloneConfig = new RedisStandaloneConfiguration();
        standaloneConfig.setHostName(redisHost);
        standaloneConfig.setPort(redisPort);
        standaloneConfig.setDatabase(redisDatabase);


        if (redisPassword != null && !redisPassword.isEmpty()) {
            standaloneConfig.setPassword(redisPassword);
        }

        // 创建连接工厂
        LettuceConnectionFactory factory = new LettuceConnectionFactory(standaloneConfig);

        // 设置超时时间（使用 Duration）
        factory.afterPropertiesSet();

        return factory;
    }
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // 设置 key 的序列化器为 String
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());

        // 设置 value 的序列化器为 JSON
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer();
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        // 启用事务支持
        template.setEnableTransactionSupport(true);


        template.afterPropertiesSet();
        return template;
    }
}
