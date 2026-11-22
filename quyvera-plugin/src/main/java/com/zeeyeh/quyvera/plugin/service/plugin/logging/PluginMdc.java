package com.zeeyeh.quyvera.plugin.service.plugin.logging;

import org.slf4j.MDC;

import java.util.Map;
import java.util.function.Supplier;

/**
 * @author Qinloren
 * @date 2026/11/17 11:21
 */
public final class PluginMdc {

    public static final String PLUGIN_ID = "pluginId";

    private PluginMdc() {
    }

    /**
     * 在指定插件上下文中执行任务。
     */
    public static void run(String pluginId, Runnable task) {
        call(pluginId, () -> {
            task.run();
            return null;
        });
    }

    /**
     * 在指定插件上下文中执行并返回结果。
     */
    public static <T> T call(String pluginId, Supplier<T> task) {
        Map<String, String> previous = MDC.getCopyOfContextMap();

        try {
            if (pluginId == null || pluginId.isBlank()) {
                MDC.remove(PLUGIN_ID);
            } else {
                MDC.put(PLUGIN_ID, pluginId);
            }

            return task.get();
        } finally {
            // 恢复执行前的 MDC，避免线程复用时上下文污染
            if (previous == null || previous.isEmpty()) {
                MDC.clear();
            } else {
                MDC.setContextMap(previous);
            }
        }
    }
}