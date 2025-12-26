package com.xidada.PayCenter.intf.utils.idempotent;

import java.lang.annotation.*;

/**
 * 幂等性注解，用于标记需要控制短时间内只能请求一次的接口
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {
    /**
     * 过期时间，默认2秒
     */
    long expireSeconds() default 2;
    /**
     * 因为是aop模式，没有办法通过代码传key, 只能从http里取，默认为token
     *
     * 特殊说明，大部分接口幂等都是insert或者update, 也就是需要登录的 ; 但是为了防刷，没登录也可能有默认token
     * 需要前端判断登录后，在需要幂等的请求 新加一个“login-token”
     */
    String key() default "login-token";
    
    /**
     * 错误提示信息
     */
    String message() default "请求过于频繁，请稍后再试";
}
