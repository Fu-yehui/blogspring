package com.roger.blogspring.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import javax.annotation.PostConstruct;

@Configuration
@EnableAspectJAutoProxy(exposeProxy = true)
public class AopConfig {


    @PostConstruct
    public void init() {
        System.out.println("=== AopConfig 初始化成功 ===");
        System.out.println("=== @EnableAspectJAutoProxy 已启用 ===");
    }
}
