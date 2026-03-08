package com.roger.blogspring.config;

import com.roger.blogspring.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler;
import org.springframework.security.access.expression.method.MethodSecurityExpressionHandler;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @Bean
    public MethodSecurityExpressionHandler methodSecurityExpressionHandler() {
        DefaultMethodSecurityExpressionHandler expressionHandler = new DefaultMethodSecurityExpressionHandler();
        return expressionHandler;
    }
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .cors().and()
                // 禁用 CSRF
                .csrf().disable()
                // 禁用 Session（使用无状态的 JWT）
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                // 配置授权规则
                .authorizeRequests()
                // 允许匿名访问的接口
                .antMatchers("/auth/login").permitAll()
                .antMatchers("/user/register").permitAll()
                .antMatchers("/article/list/**").permitAll()
                .antMatchers("/article/viewCount/**").permitAll()
                .antMatchers("/article/dynamicData/**").permitAll()
                .antMatchers("/article/detail/**").permitAll()
                .antMatchers("/article/hot").permitAll()
                .antMatchers("/category/all/**").permitAll()
                .antMatchers("/tag/**").permitAll()
                .antMatchers("/comment/list/**").permitAll()
                // 其他接口需要认证
                .anyRequest().authenticated()
                .and()
                // 添加 JWT 过滤器（在 UsernamePasswordAuthenticationFilter 之前执行）
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
    }
}