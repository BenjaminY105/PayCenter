package com.xidada.PayCenter.intf.utils.idempotent;

import com.xidada.PayCenter.intf.DO.ResponseDO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Collections;

/**
 * 幂等性控制切面
 */
@Aspect
@Component
@Slf4j
public class IdempotentAspect {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 定义切点，拦截所有标注了@Idempotent注解的方法
     */
    @Pointcut("@annotation(idempotent)")
    public void pointCut(Idempotent idempotent) {}

    /**
     * 环绕通知，实现幂等性控制逻辑
     */
    @Around("pointCut(idempotent)")
    public Object around(ProceedingJoinPoint joinPoint, Idempotent idempotent) throws Throwable {
        // 获取当前请求对象
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return joinPoint.proceed();
        }
        HttpServletRequest request = attributes.getRequest();

        String key = null;
        // 生成唯一标识：可以是token+接口路径，或者请求头中的Request-Id
        if (StringUtils.equals(idempotent.key(), "login-token")) {
            String requestId = request.getHeader("login-token");
            if (requestId == null || requestId.isEmpty()) {
                //用户没有登录token，放行，代码判断登录
                log.info("request 缺少login-token 字段");
                return joinPoint.proceed();
            }
            // 生成Redis的key
            key = "idempotent:" + requestId;
        }else{//不是登录环境的幂等，很少，需要指定http请求里的参数
            String requestId = request.getParameter(idempotent.key());
            if (requestId == null || requestId.isEmpty()) {
                //用户没有登录token，放行，代码判断登录
                log.info("request 缺少{}字段", idempotent.key());
                return joinPoint.proceed();
            }
            key = "idempotent:" + requestId;
        }


        String script = "if redis.call('exists', KEYS[1]) == 1 then return 1  else redis.call('set', KEYS[1], ARGV[1], 'EX', ARGV[2])  return 0 end";
        RedisScript<Long> redisScript = new DefaultRedisScript<>(script, Long.class);
        Long ret = stringRedisTemplate.execute(redisScript, Collections.singletonList(key), "1", String.valueOf(2));

        log.info("ret = " + ret);

        if (ret == 0) {
            return joinPoint.proceed();
        }
        log.info("多次请求 直接返回");
        //非常少见，直接写死，没必要单独写error拦截器
        if(StringUtils.equals(idempotent.key(), "out_trade_no")){
            return idempotent.message();
        }
        return ResponseDO.fail(idempotent.message());
    }

}
