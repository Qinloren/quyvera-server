package com.zeeyeh.quyvera.plugin.sdk.http;


/**
 * @author Qinloren
 * @date 2026/11/22 13:13
 */
@FunctionalInterface
public interface PluginHttpHandler {
    PluginHttpResponse handle(PluginHttpRequest request) throws Exception;
}
