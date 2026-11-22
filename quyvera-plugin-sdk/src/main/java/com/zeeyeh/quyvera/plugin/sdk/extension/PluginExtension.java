package com.zeeyeh.quyvera.plugin.sdk.extension;

import java.lang.reflect.Type;

/**
 * @author Qinloren
 * @date 2026/11/17 10:10
 */
public interface PluginExtension<I, O> {

    /**
     * 扩展的稳定标识。
     */
    String extensionId();

    /**
     * 扩展请求类型。
     */
    Type requestType();

    /**
     * 扩展响应类型。
     */
    Type responseType();

    /**
     * 执行扩展。
     */
    O execute(I request);
}
