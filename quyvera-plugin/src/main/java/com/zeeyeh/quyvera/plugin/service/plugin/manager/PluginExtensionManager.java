package com.zeeyeh.quyvera.plugin.service.plugin.manager;

import com.alibaba.fastjson2.JSON;
import com.zeeyeh.quyvera.plugin.sdk.extension.PluginExtension;
import com.zeeyeh.quyvera.plugin.sdk.extension.PluginExtensionResult;
import org.springframework.stereotype.Component;

import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author Qinloren
 * @date 2026/11/17 09:40
 */
@Component
public class PluginExtensionManager {

    private record ExtensionKey(
            String extensionId,
            String name
    ) {
    }

    private record ExtensionEntry(
            String pluginId,
            Class<?> extensionType,
            PluginExtension<?, ?> extension
    ) {
    }

    private enum PluginState {
        OPEN,
        CLOSING,
        CLOSED
    }

    private static class PluginLifecycle {

        private PluginState state = PluginState.OPEN;

        private int inFlight;
    }

    private final ReentrantLock lock = new ReentrantLock();

    private final Condition idle = lock.newCondition();

    private final Map<ExtensionKey, ExtensionEntry> extensions =
            new HashMap<>();

    private final Map<String, PluginLifecycle> lifecycles =
            new HashMap<>();

    /**
     * 注册插件扩展。
     */
    public <T> void register(
            String pluginId,
            Class<T> extensionType,
            String name,
            T extension
    ) {
        Objects.requireNonNull(pluginId, "pluginId cannot be null");
        Objects.requireNonNull(extensionType, "extensionType cannot be null");
        Objects.requireNonNull(name, "name cannot be null");
        Objects.requireNonNull(extension, "extension cannot be null");

        if (pluginId.isBlank() || name.isBlank()) {
            throw new IllegalArgumentException(
                    "pluginId and extension name cannot be blank"
            );
        }

        if (!extensionType.isInstance(extension)) {
            throw new IllegalArgumentException(
                    "Extension does not implement: "
                            + extensionType.getName()
            );
        }

        if (!(extension instanceof PluginExtension<?, ?> pluginExtension)) {
            throw new IllegalArgumentException(
                    "Extension must implement PluginExtension: "
                            + extensionType.getName()
            );
        }

        String extensionId = pluginExtension.extensionId();

        if (extensionId == null || extensionId.isBlank()) {
            throw new IllegalArgumentException(
                    "Extension ID cannot be blank"
            );
        }

        Objects.requireNonNull(
                pluginExtension.requestType(),
                "Extension requestType cannot be null"
        );

        Objects.requireNonNull(
                pluginExtension.responseType(),
                "Extension responseType cannot be null"
        );

        ExtensionKey key = new ExtensionKey(extensionId, name);

        lock.lock();
        try {
            PluginLifecycle lifecycle = lifecycles.computeIfAbsent(
                    pluginId,
                    ignored -> new PluginLifecycle()
            );

            if (lifecycle.state != PluginState.OPEN) {
                throw new IllegalStateException(
                        "Plugin is not accepting extensions: " + pluginId
                );
            }

            ExtensionEntry existing = extensions.get(key);

            if (existing != null) {
                throw new IllegalStateException(
                        "Extension already registered: "
                                + extensionId
                                + "/"
                                + name
                                + ", owner: "
                                + existing.pluginId()
                );
            }

            extensions.put(
                    key,
                    new ExtensionEntry(
                            pluginId,
                            extensionType,
                            pluginExtension
                    )
            );

        } finally {
            lock.unlock();
        }
    }

    /**
     * 远程通用扩展执行入口。
     * <p>
     * params 中的数据会按照扩展声明的 requestType 自动转换。
     */
    public PluginExtensionResult execute(
            String extensionId,
            String name,
            Map<String, Object> params
    ) {
        if (extensionId == null || extensionId.isBlank()) {
            throw new IllegalArgumentException("Extension ID cannot be blank");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Extension name cannot be blank");
        }

        ExtensionKey key = new ExtensionKey(extensionId, name);

        ExtensionEntry entry;
        PluginLifecycle lifecycle;

        lock.lock();
        try {
            entry = extensions.get(key);

            if (entry == null) {
                throw new IllegalArgumentException(
                        "Extension not found: " + extensionId + "/" + name
                );
            }

            lifecycle = lifecycles.get(entry.pluginId());

            if (lifecycle == null
                    || lifecycle.state != PluginState.OPEN) {
                throw new IllegalStateException(
                        "Plugin extension is unavailable: "
                                + entry.pluginId()
                );
            }

            lifecycle.inFlight++;

        } finally {
            lock.unlock();
        }

        try {
            PluginExtension<?, ?> extension = entry.extension();

            // 1. 根据扩展声明的请求类型转换参数
            Type requestType = extension.requestType();

            Object request = JSON.parseObject(
                    JSON.toJSONString(params == null ? Map.of() : params),
                    requestType
            );

            // 2. 检查请求对象类型
            Class<?> requestClass = resolveRawClass(requestType);

            if (request != null && !requestClass.isInstance(request)) {
                throw new IllegalStateException(
                        "Extension request type mismatch: "
                                + extensionId
                                + ", expected: "
                                + requestType.getTypeName()
                                + ", actual: "
                                + request.getClass().getName()
                );
            }

            // 3. 执行扩展
            Object result = invokeExtension(extension, request);

            // 4. 检查响应类型
            Type responseType = extension.responseType();

            Object convertedResult = null;

            if (result != null) {
                String json = JSON.toJSONString(result);

                // 按照声明的响应类型重新转换，
                // 同时处理 ParameterizedType 中的泛型参数。
                convertedResult = JSON.parseObject(json, responseType);

                Class<?> responseClass = resolveRawClass(responseType);

                if (convertedResult != null
                        && !responseClass.isInstance(convertedResult)) {
                    throw new IllegalStateException(
                            "Extension response type mismatch: "
                                    + extensionId
                                    + ", expected: "
                                    + responseType.getTypeName()
                                    + ", actual: "
                                    + convertedResult.getClass().getName()
                    );
                }
            }

            // 5. 包装有类型信息的结果
            return new PluginExtensionResult(
                    extensionId,
                    name,
                    responseType.getTypeName(),
                    JSON.toJSONString(convertedResult)
            );

        } finally {
            lock.lock();
            try {
                lifecycle.inFlight--;

                if (lifecycle.inFlight == 0) {
                    idle.signalAll();
                }

            } finally {
                lock.unlock();
            }
        }
    }

    /**
     * 调用泛型扩展。
     * <p>
     * Java 泛型擦除只影响编译期签名；
     * 请求和响应类型已经由扩展实例显式声明。
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private Object invokeExtension(
            PluginExtension extension,
            Object request
    ) {
        return extension.execute(request);
    }

    /**
     * 获取 Type 对应的原始 Class。
     */
    private Class<?> resolveRawClass(Type type) {
        if (type instanceof Class<?> clazz) {
            return clazz;
        }

        if (type instanceof ParameterizedType parameterizedType) {
            return resolveRawClass(parameterizedType.getRawType());
        }

        if (type instanceof GenericArrayType arrayType) {
            Class<?> componentClass = resolveRawClass(
                    arrayType.getGenericComponentType()
            );

            return java.lang.reflect.Array
                    .newInstance(componentClass, 0)
                    .getClass();
        }

        if (type instanceof WildcardType wildcardType) {
            Type[] upperBounds = wildcardType.getUpperBounds();

            if (upperBounds.length > 0) {
                return resolveRawClass(upperBounds[0]);
            }
        }

        throw new IllegalArgumentException(
                "Unsupported extension type: " + type.getTypeName()
        );
    }

    /**
     * 关闭插件扩展入口，并等待执行中的扩展调用结束。
     */
    public void closePlugin(String pluginId) {
        Objects.requireNonNull(pluginId, "pluginId cannot be null");

        lock.lock();
        try {
            PluginLifecycle lifecycle = lifecycles.get(pluginId);

            if (lifecycle == null || lifecycle.state == PluginState.CLOSED) {
                return;
            }

            lifecycle.state = PluginState.CLOSING;

            while (lifecycle.inFlight > 0) {
                try {
                    idle.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();

                    throw new IllegalStateException(
                            "Interrupted while waiting for plugin extensions: "
                                    + pluginId,
                            e
                    );
                }
            }

        } finally {
            lock.unlock();
        }
    }

    /**
     * 注销插件注册的所有扩展。
     */
    public void unregisterPlugin(String pluginId) {
        Objects.requireNonNull(pluginId, "pluginId cannot be null");

        lock.lock();
        try {
            PluginLifecycle lifecycle = lifecycles.get(pluginId);

            if (lifecycle != null) {
                if (lifecycle.state != PluginState.CLOSING
                        && lifecycle.state != PluginState.CLOSED) {
                    throw new IllegalStateException(
                            "Plugin must be closed before unregistering: "
                                    + pluginId
                    );
                }

                if (lifecycle.inFlight > 0) {
                    throw new IllegalStateException(
                            "Plugin still has active extension calls: "
                                    + pluginId
                    );
                }

                lifecycle.state = PluginState.CLOSED;
            }

            extensions.entrySet().removeIf(
                    entry -> entry.getValue().pluginId().equals(pluginId)
            );

            lifecycles.remove(pluginId);

        } finally {
            lock.unlock();
        }
    }

    public int countByPlugin(String pluginId) {
        lock.lock();
        try {
            return (int) extensions.values().stream()
                    .filter(entry -> entry.pluginId().equals(pluginId))
                    .count();
        } finally {
            lock.unlock();
        }
    }

    public int count() {
        lock.lock();
        try {
            return extensions.size();
        } finally {
            lock.unlock();
        }
    }
}