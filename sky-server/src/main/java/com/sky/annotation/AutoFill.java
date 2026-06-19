package com.sky.annotation;

import com.sky.enumeration.OperationType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 自定义注解，用于标识需要自动填充的字段
 */
// 表示注解只能加在方法上
// @Target规定注解可以用在什么地方(类，方法，字段)
@Target(ElementType.METHOD)
// 表示注解在运行时保留
// 规定生命周期，通常RUNTIME才能通过反射读取
@Retention(RetentionPolicy.RUNTIME)
public @interface AutoFill {
    // 数据库操作类型 UPDATE INSERT
    OperationType value();
}

