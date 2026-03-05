package com.roger.blogspring.config;

import org.aspectj.lang.annotation.Aspect;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;

@Configuration
@ComponentScan(
        basePackages = {"com.roger.blogspring.aspect.service","com.roger.blogspring.dao","com.roger.blogspring.filter","com.roger.blogspring.service","com.roger.blogspring.task","com.roger.blogspring.util"},
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = {
                        Controller.class,
                        RestController.class
                })
        }
)
@Import({ServiceConfig.class, CorsConfig.class, AopConfig.class, RedisConfig.class, ScheduleConfig.class, CachingConfig.class})
public class RootConfig {
    // ...
}
