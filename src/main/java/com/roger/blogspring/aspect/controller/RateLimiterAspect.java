package com.roger.blogspring.aspect.controller;

import com.roger.blogspring.annotation.RateLimit;
import com.roger.blogspring.constant.ErrorCode;
import com.roger.blogspring.exception.UserException;
import com.roger.blogspring.util.IpUtil;
import com.roger.blogspring.util.RedisUtil;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

import java.util.Arrays;
import java.util.List;

import static com.roger.blogspring.constant.CachaKeyPrefixEnum.IP_RATE_LIMIT;

/**
 * 当前Aspect作用于Controller层，所以需要注册在WebApplicationContext中,也就是RateLimitAspect需要被WebConfig注册
 * 同时，WebConfig也要导入AopConfig--因为需要EnableAspectJAutoProxy来开启aspect注解
 *
 * spring只允许aop代理同一个上下文中的Bean，所以需要将RateLimitAspect注册到WebApplicationContext中
 *
 * 如果存在作用于service层的Aspect,则需要被RootConfig注册，也就是被ComponentScan扫描到
 * 同时RootConfig也需要导入AopConfig来开启aspect注解
 */
@Aspect
@Component
public class RateLimiterAspect {

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private RedisScript<Long> limitScript; // 注入刚才配置的脚本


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
        List<String> keys = Arrays.asList(key);
        System.out.println("执行lua: "+limitScript.getScriptAsString()+" keys: "+keys+" max: "+maxRequests+" timeout: "+timeout);
        Long result = redisUtil.executeRateLimit(limitScript, keys,  maxRequests, timeout);
        // 根据脚本返回结果判断 (假设脚本返回 1 允许，0 拒绝)
        if( result == null || result != 1L){
            throw new UserException(ErrorCode.RATE_LIMIT);
        }
    }
}
