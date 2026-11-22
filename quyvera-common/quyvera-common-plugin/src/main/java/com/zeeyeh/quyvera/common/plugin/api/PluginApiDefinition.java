package com.zeeyeh.quyvera.common.plugin.api;

import lombok.Getter;

import java.lang.reflect.Method;
import java.lang.reflect.Type;

/**
 * @author Qinloren
 * @date 2026/11/16 22:09
 */
@Getter
public class PluginApiDefinition {

    /**
     * API 唯一标识
     */
    private final String name;

    /**
     * API 所属 Spring Bean
     */
    private final Object bean;

    /**
     * 实际可调用的方法（可能是代理类接口方法）
     */
    private final Method method;

    /**
     * 参数名称
     */
    private final String[] parameterNames;

    /**
     * 参数泛型类型
     */
    private final Type[] genericParameterTypes;

    public PluginApiDefinition(
            String name,
            Object bean,
            Method method,
            String[] parameterNames
    ) {
        this.name = name;
        this.bean = bean;
        this.method = method;
        this.parameterNames = parameterNames.clone();
        this.genericParameterTypes = method.getGenericParameterTypes();
    }
}
