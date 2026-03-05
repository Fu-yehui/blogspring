package com.roger.blogspring.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@Configuration
@EnableWebMvc
@ComponentScan(
        basePackages = {"com.roger.blogspring.controller", "com.roger.blogspring.aspect.controller","com.roger.blogspring.exception"}
)
@Import({AopConfig.class, SecurityConfig.class})
public class WebConfig {
    // Web MVC配置
}