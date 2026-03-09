INSERT INTO blogspring.article (title,content,summary,cover_image,user_id,category_id,view_count,like_count,status,is_top,created_time,updated_time,comment_count) VALUES
	 ('欢迎使用BlogSpring博客系统','# 欢迎使用

这是您的第一篇博客文章！

## 系统特点

- 基于Spring框架的传统架构
- 前后端分离设计
- 支持Markdown格式
- 完善的权限管理','欢迎使用BlogSpring博客系统的介绍文章',NULL,4,1,60,1,1,0,'2026-03-27 19:12:35','2026-03-08 10:45:00',7),
	 ('Spring Boot实战入门指南','# Spring Boot入门

## 什么是Spring Boot
Spring Boot是Spring框架的一个扩展，它简化了Spring应用的初始搭建以及开发过程。

## 核心特性
- 自动配置
- 起步依赖
- 内嵌服务器
- 生产就绪','Spring Boot入门教程，详细介绍Spring Boot的核心概念和使用方法','',6,1,145,49,1,1,'2026-03-02 03:57:30','2026-03-08 07:00:00',58),
	 ('Vue3 Composition API详解','# Vue3 Composition API

## 什么是Composition API
Vue3引入的Composition API是一种全新的API风格，提供了更灵活的组件逻辑组织方式。

## 核心概念
- setup函数
- reactive
- ref
- computed','深入讲解Vue3 Composition API的使用方法和最佳实践','',7,1,110,15,1,0,'2026-03-02 03:57:30','2026-03-08 07:00:00',0),
	 ('MySQL性能优化实战','# MySQL性能优化

## 索引优化
合理的索引设计是提升查询性能的关键。

## 查询优化
- 避免全表扫描
- 合理使用JOIN
- 优化WHERE条件','MySQL数据库性能优化的实用技巧和案例分析','',2,3,240,46,1,1,'2026-03-02 03:57:30','2026-03-08 07:00:00',3),
	 ('Java并发编程核心技术','# Java并发编程

## 线程基础
Java中的线程创建和管理方式。

## 同步机制
- synchronized关键字
- Lock接口
- volatile关键字','Java并发编程的核心技术和实践经验分享','',4,1,192,31,1,0,'2026-03-02 03:57:30','2026-03-08 07:00:00',0),
	 ('前端工程化实践','# 前端工程化

## 构建工具
现代化前端构建工具的使用。

## 代码规范
团队协作中的代码质量管理。','前端工程化的完整解决方案和实施经验','',9,2,123,18,1,0,'2026-03-02 03:57:30','2026-03-08 07:00:00',0),
	 ('spring事务','# 关于spring事务的回滚

------------
不能在service中使用try-catch捕获 进行数据库 insert/update/delete 操作时，出现的异常，就算在catch中抛出异常，同样会被spring忽略，导致事务无法正确回滚','# 关于spring事务的回滚

---','',16,3,3,0,1,0,'2026-03-04 20:25:54','2026-03-05 19:50:00',0),
	 ('关于WebApplicationContext和RootApplicationContext','# 关于WebApplicationContext和RootApplicationContext
## RateLimitAspect
```java
@Aspect
@Component
public class RateLimitAspect {
   
    @Autowired
    private RedisUtil redisUtil;

    @Pointcut("@annotation(com.roger.blogspring.annotation.RateLimit)")
    public void rateLimitPointCut() {}

    @Before("@annotation(rateLimit)")
    public void before(JoinPoint joinPoint, RateLimit rateLimit) {

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if(attributes == null){
            System.out.println("无法获取到请求上下文");
            return;
        }
        int maxRequests = rateLimit.value();
        int timeout = rateLimit.timeout();
        HttpServletRequest request = attributes.getRequest();
        String ip = IpUtil.getIpAddr(request);
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();
        String key = IP_RATE_LIMIT.getKey()+className+":"+methodName+":"+ip;
        Long count = redisUtil.increment(key);
        if(count == 1){
            redisUtil.expire(key,timeout);
        }
        if(count > maxRequests){
            throw new UserException(ErrorCode.RATE_LIMIT);
        }
    }
}
```
```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {
    int value() default 10;
    int timeout() default 60;
}
``` 
当前Aspect作用于Controller层，所以需要注册在WebApplicationContext中,也就是RateLimitAspect需要被WebConfig注册。

 同时，WebConfig也要导入AopConfig--因为需要EnableAspectJAutoProxy来开启aspect注解。
 
## spring只允许aop代理同一个上下文中的Bean
所以需要将RateLimitAspect注册到WebApplicationContext中

### 如果存在作用于service层的Aspect
则需要被RootConfig注册，也就是被ComponentScan扫描到，同时RootConfig也需要导入AopConfig来开启aspect注解。','Aspect分别在WebapplicationContext和RootApplicationContext中的注册','',16,3,9,1,1,0,'2026-03-05 19:39:57','2026-03-08 07:00:00',0),
	 ('SpringBoot的自动配置','
#  Spring Boot 自动配置具体流程

 ## 一、核心配置文件

  Spring Boot 自动配置主要依赖以下配置文件：

 ### 1. spring.factories (Spring Boot 2.x)

   位置：META-INF/spring.factories

  #### Auto Configuration Import Listeners
  org.springframework.boot.autoconfigure.AutoConfigurationImportListener=\\
  org.springframework.boot.autoconfigure.condition.ConditionEvaluationReportAutoConfigurationImportListener

  #### Auto Configuration Import Filters
  org.springframework.boot.autoconfigure.AutoConfigurationImportFilter=\\
  org.springframework.boot.autoconfigure.condition.OnBeanCondition,\\
  org.springframework.boot.autoconfigure.condition.OnClassCondition,\\
  org.springframework.boot.autoconfigure.condition.OnWebApplicationCondition

 ### 2. AutoConfiguration.imports (Spring Boot 2.7+/3.x)

  位置：META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports

 ### 3. spring-autoconfigure-metadata.properties

  存储所有自动配置类的元数据和条件信息

  ---
 ## 二、自动配置流程图
```java
 ┌─────────────────────────────────────────────────────────────────┐
  │  1. SpringApplication.run() 启动                                │
  └────────────────────────┬────────────────────────────────────────┘
                           │
                           ▼
  ┌─────────────────────────────────────────────────────────────────┐
  │  2. 获取 EnableAutoConfiguration 注解                            │
  │     @SpringBootApplication =                                     │
  │       @Configuration                                           │
  │       @ComponentScan                                           │
  │       @EnableAutoConfiguration                                 │
  └────────────────────────┬────────────────────────────────────────┘
                           │
                           ▼
  ┌─────────────────────────────────────────────────────────────────┐
  │  3. SPI 机制加载配置类                                          │
  │     SpringFactoriesLoader.loadFactoryNames()                    │
  │     读取 META-INF/spring.factories 或                           │
  │     META-INF/spring/org.springframework.boot.autoconfigure.     │
  │                        AutoConfiguration.imports                │
  │     获取所有自动配置类全限定名列表                               │
  └────────────────────────┬────────────────────────────────────────┘
                           │
                           ▼
  ┌─────────────────────────────────────────────────────────────────┐
  │  4. 去重与排序                                                  │
  │     - 去除重复配置类                                           │
  │     - 根据 @AutoConfigureBefore/@AutoConfigureAfter 排序        │
  └────────────────────────┬────────────────────────────────────────┘
                           │
                           ▼
  ┌─────────────────────────────────────────────────────────────────┐
  │  5. 条件过滤 (核心步骤)                                         │
  │     AutoConfigurationImportSelector.selectImports()             │
  │     通过 AutoConfigurationImportFilter 进行过滤:                │
  │                                                                 │
  │     • OnClassCondition      - 检查类路径是否存在指定类          │
  │     • OnBeanCondition       - 检查容器中是否存在指定 Bean       │
  │     • OnWebApplicationCondition - 检查是否为 Web 应用           │
  │                                                                 │
  │     条件注解: @ConditionalOnClass, @ConditionalOnBean,          │
  │              @ConditionalOnMissingBean, @ConditionalOnProperty  │
  └────────────────────────┬────────────────────────────────────────┘
                           │
                           ▼
  ┌─────────────────────────────────────────────────────────────────┐
  │  6. 生成条件评估报告                                            │
  │     ConditionEvaluationReportLoggingListener                    │
  │     记录哪些配置匹配成功，哪些未匹配 (DEBUG 日志)                │
  └────────────────────────┬────────────────────────────────────────┘
                           │
                           ▼
  ┌─────────────────────────────────────────────────────────────────┐
  │  7. 注册配置类到容器                                            │
  │     将通过过滤的配置类注册为 BeanDefinition                      │
  └────────────────────────┬────────────────────────────────────────┘
                           │
                           ▼
  ┌─────────────────────────────────────────────────────────────────┐
  │  8. 执行配置类                                                  │
  │     - 解析 @Configuration 配置类                                │
  │     - 执行 @Bean 方法，创建 Bean 实例                            │
  │     - 处理 @ConfigurationProperties 绑定配置属性                │
  └─────────────────────────────────────────────────────────────────┘
```
  

  ---
  ## 三、关键组件说明
```java
  ┌──────────────────────────────────────────────────────────┬──────────────────────────────────────┐
  │                           组件                           │                 作用                 │
  ├──────────────────────────────────────────────────────────┼──────────────────────────────────────┤
  │ @EnableAutoConfiguration                                 │ 开启自动配置的入口注解               │
  ├──────────────────────────────────────────────────────────┼──────────────────────────────────────┤
  │ AutoConfigurationImportSelector                          │ 核心选择器，负责加载和筛选配置类     │
  ├──────────────────────────────────────────────────────────┼──────────────────────────────────────┤
  │ SpringFactoriesLoader                                    │ SPI 机制实现，加载 META-INF 下的配置 │
  ├──────────────────────────────────────────────────────────┼──────────────────────────────────────┤
  │ OnClassCondition                                         │ 类路径条件判断                       │
  ├──────────────────────────────────────────────────────────┼──────────────────────────────────────┤
  │ OnBeanCondition                                          │ Bean 存在性条件判断                  │
  ├──────────────────────────────────────────────────────────┼──────────────────────────────────────┤
  │ OnWebApplicationCondition                                │ Web 应用条件判断                     │
  ├──────────────────────────────────────────────────────────┼──────────────────────────────────────┤
  │ ConditionEvaluationReportAutoConfigurationImportListener │ 生成条件匹配报告                     │
  └──────────────────────────────────────────────────────────┴──────────────────────────────────────┘

```
  ---
 ## 四、自动配置类示例分析

  从 spring-autoconfigure-metadata.properties 可以看到配置类的条件：

  ### AOP 自动配置
  org.springframework.boot.autoconfigure.aop.AopAutoConfiguration=
  org.springframework.boot.autoconfigure.aop.AopAutoConfiguration$AspectJAutoProxyingConfiguration=
  org.springframework.boot.autoconfigure.aop.AopAutoConfiguration$AspectJAutoProxyingConfiguration.ConditionalOnClass=org.aspectj.weaver.Advice

  ### RabbitMQ 自动配置
  org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration=
  org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration.ConditionalOnClass=com.rabbitmq.client.Channel,org.springframework.amqp.rabbit.core.RabbitTemplate

  ### Cache 自动配置 (有依赖顺序)
  org.springframework.boot.autoconfigure.cache.CacheAutoConfiguration=
  org.springframework.boot.autoconfigure.cache.CacheAutoConfiguration.AutoConfigureAfter=org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration,org.springfram
  ework.boot.autoconfigure.data.redis.RedisAutoConfiguration

  ---
 ## 五、条件注解汇总

```java
  ┌───────────────────────────────┬──────────────────────────────────────┐
  │           条件注解            │                 说明                 │
  ├───────────────────────────────┼──────────────────────────────────────┤
  │ @ConditionalOnClass           │ 类路径存在指定类时生效               │
  ├───────────────────────────────┼──────────────────────────────────────┤
  │ @ConditionalOnMissingClass    │ 类路径不存在指定类时生效             │
  ├───────────────────────────────┼──────────────────────────────────────┤
  │ @ConditionalOnBean            │ 容器中存在指定 Bean 时生效           │
  ├───────────────────────────────┼──────────────────────────────────────┤
  │ @ConditionalOnMissingBean     │ 容器中不存在指定 Bean 时生效         │
  ├───────────────────────────────┼──────────────────────────────────────┤
  │ @ConditionalOnProperty        │ 配置文件存在指定属性时生效           │
  ├───────────────────────────────┼──────────────────────────────────────┤
  │ @ConditionalOnWebApplication  │ 是 Web 应用时生效                    │
  ├───────────────────────────────┼──────────────────────────────────────┤
  │ @ConditionalOnSingleCandidate │ 容器中只有一个指定类型的 Bean 时生效 │
  └───────────────────────────────┴──────────────────────────────────────┘
```

  ---
  ## 六、自定义 Starter 步骤

  1. 创建工程: xxx-spring-boot-starter

  2. 创建自动配置类: 使用 @Configuration + @Conditional 系列注解

  3. 创建配置属性类: 使用 @ConfigurationProperties

  4. 创建 spring.factories:
  org.springframework.boot.autoconfigure.EnableAutoConfiguration=\\
  com.xxx.XxxAutoConfiguration

-------------

  这就是 Spring Boot 自动配置的完整流程！
','关于SpringBoot的自动配置流程','',1,3,11,1,1,0,'2026-03-07 16:29:06','2026-03-08 07:00:00',0),
	 ('配置类中，Environment存在未初始化的情况',' # ServiceConfig配置类中，标注了@Autowire注解的Environment字段存在未初始化就被调用的情况
```java

@Configuration
@PropertySource("classpath:jdbc.properties")
@EnableTransactionManagement
public class ServiceConfig {
   @Autowired
   private Environment environment;
  @Bean
    public DataSource dataSource() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(environment.getProperty("jdbc.url"));
        dataSource.setUsername(environment.getProperty("jdbc.username"));
        dataSource.setPassword(environment.getProperty("jdbc.password"));
        dataSource.setDriverClassName(environment.getProperty("jdbc.driverClassName"));

        return dataSource;
    }
// 2. 配置 SqlSessionFactory
    @Bean(name = "sqlSessionFactory")
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
       ...
    }

    // 3. 配置 Mapper 接口扫描（方式一：使用 MapperScannerConfigurer）
    @Bean
    public MapperScannerConfigurer mapperScannerConfigurer() {
        ...
    }

```
如上代码，在datasource中，enviroment = Null,在bean初始化时会报错

------
## 根本原因：MapperScannerConfigurer 实现了 BeanDefinitionRegistryPostProcessor

  Spring 启动顺序：
  1. 创建 ServiceConfig 实例
  2. MapperScannerConfigurer（BeanDefinitionRegistryPostProcessor）开始扫描 Mapper
  3. MapperScannerConfigurer 需要 sqlSessionFactory → 触发 sqlSessionFactory()
  4. sqlSessionFactory 需要 dataSource → 触发 dataSource()
  5. 此时 @Autowired 字段注入还未执行！environment = null
  6. → NullPointerException

 ### 关键点

  BeanDefinitionRegistryPostProcessor 是 Spring 中最早执行的扩展点之一，它在普通 Bean 的属性注入之前就会执行。

  你的 mapperScannerConfigurer() 方法返回的就是 MapperScannerConfigurer：

 ```java
 @Bean
  public MapperScannerConfigurer mapperScannerConfigurer() {
      MapperScannerConfigurer scanner = new MapperScannerConfigurer();
      scanner.setSqlSessionFactoryBeanName("sqlSessionFactory");  // 这里触发了提前初始化
      ...
  }
```

  当 Spring 看到 sqlSessionFactoryBeanName = "sqlSessionFactory"，就会去查找这个 Bean，从而触发整个依赖链的提前初始化。

  解决方案

  方法参数注入可以绕过这个问题，因为 Spring 在调用方法时会自动从容器中查找参数，而不是依赖实例字段：
```java
  @Bean
  public DataSource dataSource(Environment environment) {  // Spring 自动从容器获取
      ...
  }
```

  这样即使 ServiceConfig 实例的字段还没注入，方法参数也能正确获取到 Environment Bean。

```java
package com.roger.blogspring.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.mapper.MapperScannerConfigurer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.annotation.PostConstruct;

import javax.sql.DataSource;
import java.io.FileWriter;
import java.io.IOException;

@Configuration
@PropertySource("classpath:jdbc.properties")
@EnableTransactionManagement
public class ServiceConfig {


//    @Autowired
//    private Environment environment;


    }
    @Bean
    public DataSource dataSource(Environment environment) {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(environment.getProperty("jdbc.url"));
        dataSource.setUsername(environment.getProperty("jdbc.username"));
        dataSource.setPassword(environment.getProperty("jdbc.password"));
        dataSource.setDriverClassName(environment.getProperty("jdbc.driverClassName"));

        return dataSource;
    }

    // 2. 配置 SqlSessionFactory
    @Bean(name = "sqlSessionFactory")
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
        SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);

         factoryBean.setConfigLocation(new ClassPathResource("mybatis-config.xml"));


         factoryBean.setMapperLocations(new PathMatchingResourcePatternResolver()
                 .getResources("classpath:mapper/*.xml"));


        return factoryBean.getObject();
    }

    // 3. 配置 Mapper 接口扫描（方式一：使用 MapperScannerConfigurer）
    @Bean
    public MapperScannerConfigurer mapperScannerConfigurer() {
        MapperScannerConfigurer scanner = new MapperScannerConfigurer();

        scanner.setBasePackage("xxx.xxx.xxx.xx");
scanner.setSqlSessionFactoryBeanName("sqlSessionFactory");
        return scanner;
    }

    // 4. 配置事务管理器（如果需要）
    @Bean
    public DataSourceTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
```','ServiceConfig配置类中，标注了@Autowire注解的Environment字段存在未初始化就被调用的情况','',1,3,15,2,1,0,'2026-03-07 23:10:15','2026-03-08 10:05:00',0);
