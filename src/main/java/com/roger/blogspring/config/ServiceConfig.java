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
//@Import(AopConfig.class)
public class ServiceConfig {

//
//    @Autowired
//    private Environment environment;

    @PostConstruct
    public void init() {
        System.out.println("=== ServiceConfig @PostConstruct init() 方法被调用 ===");
//        System.out.println("ServiceConfig.environment :" + (environment!=null));
//        if(environment!=null) {
//            System.out.println("ServiceConfig.environment.getProperty(\"jdbc.url\") :" + environment.getProperty("jdbc.url","default value"));
//        }

    }
    @Bean
    public DataSource dataSource(Environment environment) {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(environment.getProperty("jdbc.url"));
        dataSource.setUsername(environment.getProperty("jdbc.username"));
        dataSource.setPassword(environment.getProperty("jdbc.password"));
        dataSource.setDriverClassName(environment.getProperty("jdbc.driverClassName"));
//        dataSource.setJdbcUrl("jdbc:mysql://localhost:3306/blogspring?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=UTC&allowMultiQueries=true");
//        dataSource.setUsername("root");
//        dataSource.setPassword("1234");
//        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        return dataSource;
    }

    // 2. 配置 SqlSessionFactory
    @Bean(name = "sqlSessionFactory")
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
        SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);
        // 设置 MyBatis 全局配置文件路径（如果仍有部分配置需要 XML，可以保留）
         factoryBean.setConfigLocation(new ClassPathResource("mybatis-config.xml"));

        // 设置 mapper XML 文件的路径（如果使用 XML 映射）
         factoryBean.setMapperLocations(new PathMatchingResourcePatternResolver()
                 .getResources("classpath:mapper/*.xml"));
//                 .getResources("classpath:mapper/UserDao.xml"));

        // 注意：别名包已经在mybatis-config.xml中配置，这里不需要重复设置
        // factoryBean.setTypeAliasesPackage("com.roger.blogspring.entity");

        // 可选：设置插件（例如分页插件）
        // factoryBean.setPlugins(new Interceptor[]{new PageInterceptor()});

        return factoryBean.getObject();
    }

    // 3. 配置 Mapper 接口扫描（方式一：使用 MapperScannerConfigurer）
    @Bean
    public MapperScannerConfigurer mapperScannerConfigurer() {
        MapperScannerConfigurer scanner = new MapperScannerConfigurer();
        // 指定 mapper 接口所在的包
        scanner.setBasePackage("com.roger.blogspring.dao");
        // 可选：指定 SqlSessionFactory 的 bean 名称（如果存在多个）
        scanner.setSqlSessionFactoryBeanName("sqlSessionFactory");
        return scanner;
    }

    // 4. 配置事务管理器（如果需要）
    @Bean
    public DataSourceTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}