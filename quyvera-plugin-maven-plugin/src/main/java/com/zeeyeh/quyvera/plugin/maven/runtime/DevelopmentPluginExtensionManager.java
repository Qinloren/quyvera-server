package com.zeeyeh.quyvera.plugin.maven.runtime;

import com.alibaba.fastjson2.JSON;
import com.zeeyeh.quyvera.plugin.sdk.extension.PluginExtension;
import com.zeeyeh.quyvera.plugin.sdk.extension.PluginExtensionResult;
import lombok.Getter;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * @author Qinloren
 * @date 2026/11/18 12:19
 */
public final class DevelopmentPluginExtensionManager {

    /**
     * Extension 状态。
     */
    private enum PluginState {

        /**
         * 正常运行。
         */
        OPEN,

        /**
         * 正在关闭。
         */
        CLOSING,

        /**
         * 已关闭。
         */
        CLOSED
    }

    /**
     * Extension Key。
     */
    private record ExtensionKey(
            String extensionId,
            String name
    ) {
    }

    /**
     * Extension 注册信息。
     */
    private static final class ExtensionHolder {

        private final String pluginId;

        private final Class<?> extensionType;

        private final String name;

        private final Object extension;

        private final PluginExtension pluginExtension;

        private final AtomicInteger invocations =
                new AtomicInteger();

        private ExtensionHolder(
                String pluginId,
                Class<?> extensionType,
                String name,
                Object extension
        ) {
            this.pluginId = pluginId;
            this.extensionType = extensionType;
            this.name = name;
            this.extension = extension;

            if (!(extension instanceof PluginExtension)) {
                throw new IllegalArgumentException(
                        "Extension 必须实现 PluginExtension: "
                                + extension.getClass().getName()
                );
            }

            this.pluginExtension =
                    (PluginExtension) extension;
        }

        private void enter() {
            invocations.incrementAndGet();
        }

        private void leave() {
            invocations.decrementAndGet();
        }

        private int invocationCount() {
            return invocations.get();
        }

        public Object getExtension() {
            return extension;
        }
    }

    /**
     * Extension 注册表。
     */
    private final ConcurrentMap<ExtensionKey, ExtensionHolder>
            extensions = new ConcurrentHashMap<>();

    /**
     * 插件状态。
     */
    private final ConcurrentMap<String, PluginState>
            pluginStates = new ConcurrentHashMap<>();

    /**
     * 插件正在执行的调用数量。
     */
    private final ConcurrentMap<String, AtomicInteger>
            pluginInvocations = new ConcurrentHashMap<>();

    /**
     * 读写锁。
     *
     * <p>
     * 注册和注销属于写操作。
     * Extension 执行属于读操作。
     * </p>
     */
    private final ReentrantReadWriteLock lifecycleLock =
            new ReentrantReadWriteLock();

    /**
     * 开启插件。
     *
     * @param pluginId 插件 ID
     */
    public void openPlugin(String pluginId) {

        requirePluginId(pluginId);

        lifecycleLock.writeLock().lock();

        try {
            PluginState state =
                    pluginStates.get(pluginId);

            if (state == PluginState.OPEN) {
                throw new IllegalStateException(
                        "插件已经处于 OPEN 状态: " + pluginId
                );
            }

            if (state == PluginState.CLOSING) {
                throw new IllegalStateException(
                        "插件正在关闭: " + pluginId
                );
            }

            pluginStates.put(
                    pluginId,
                    PluginState.OPEN
            );

            pluginInvocations.putIfAbsent(
                    pluginId,
                    new AtomicInteger()
            );

        } finally {
            lifecycleLock.writeLock().unlock();
        }
    }

    /**
     * 注册 Extension。
     *
     * @param pluginId      插件 ID
     * @param extensionType Extension 类型
     * @param name          Extension 名称
     * @param extension     Extension 实例
     */
    public void register(
            String pluginId,
            Class<?> extensionType,
            String name,
            Object extension
    ) {

        requirePluginId(pluginId);

        Objects.requireNonNull(
                extensionType,
                "extensionType"
        );

        requireName(name);

        Objects.requireNonNull(
                extension,
                "extension"
        );

        lifecycleLock.writeLock().lock();

        try {
            PluginState state =
                    pluginStates.get(pluginId);

            if (state != PluginState.OPEN) {
                throw new IllegalStateException(
                        "插件当前不可注册 Extension: "
                                + pluginId
                                + ", state="
                                + state
                );
            }

            if (!extensionType.isInstance(extension)) {
                throw new IllegalArgumentException(
                        "Extension 类型不匹配。"
                                + "expected="
                                + extensionType.getName()
                                + ", actual="
                                + extension.getClass().getName()
                );
            }

            ExtensionKey key =
                    new ExtensionKey(
                            extensionType.getName(),
                            name
                    );

            ExtensionHolder holder =
                    new ExtensionHolder(
                            pluginId,
                            extensionType,
                            name,
                            extension
                    );

            ExtensionHolder old =
                    extensions.putIfAbsent(
                            key,
                            holder
                    );

            if (old != null) {
                throw new IllegalStateException(
                        "Extension 已经注册: "
                                + extensionType.getName()
                                + "/"
                                + name
                );
            }

        } finally {
            lifecycleLock.writeLock().unlock();
        }
    }

    /**
     * 执行 Extension。
     *
     * @param extensionId Extension ID
     * @param name        Extension 名称
     * @param params      请求参数
     * @return Extension 执行结果
     */
    public PluginExtensionResult execute(
            String extensionId,
            String name,
            Object params
    ) {

        requireExtensionId(extensionId);
        requireName(name);

        lifecycleLock.readLock().lock();

        ExtensionHolder holder = null;

        try {

            ExtensionKey key =
                    new ExtensionKey(
                            extensionId,
                            name
                    );

            holder = extensions.get(key);

            if (holder == null) {
                throw new IllegalStateException(
                        "Extension not found: "
                                + extensionId
                                + "/"
                                + name
                );
            }

            PluginState state =
                    pluginStates.get(holder.pluginId);

            if (state != PluginState.OPEN) {
                throw new IllegalStateException(
                        "插件当前不可执行 Extension: "
                                + holder.pluginId
                                + ", state="
                                + state
                );
            }

            holder.enter();

            AtomicInteger counter =
                    pluginInvocations.computeIfAbsent(
                            holder.pluginId,
                            ignored -> new AtomicInteger()
                    );

            counter.incrementAndGet();

            try {
                return invoke(
                        holder,
                        params
                );
            } finally {
                counter.decrementAndGet();
                holder.leave();
            }

        } finally {
            lifecycleLock.readLock().unlock();
        }
    }

    /**
     * 类型安全的 Extension 执行入口。
     *
     * <p>
     * 供测试代码直接使用。
     * </p>
     *
     * @param extensionType Extension 类型
     * @param name          Extension 名称
     * @param params        请求参数
     * @param responseType  返回类型
     * @param <T>           返回类型
     * @return 转换后的结果
     */
    public <T> T execute(
            Class<?> extensionType,
            String name,
            Object params,
            Class<T> responseType
    ) {

        Objects.requireNonNull(
                extensionType,
                "extensionType"
        );

        Objects.requireNonNull(
                responseType,
                "responseType"
        );

        PluginExtensionResult result =
                execute(
                        extensionType.getName(),
                        name,
                        params
                );

        if (result == null) {
            return null;
        }

        if (result.getResultJson() == null) {
            return null;
        }

        return JSON.parseObject(
                result.getResultJson(),
                responseType
        );
    }

    /**
     * 执行 Extension，并返回原始结果。
     *
     * @param extensionType Extension 类型
     * @param name          Extension 名称
     * @param params        参数
     * @return 执行结果
     */
    public PluginExtensionResult execute(
            Class<?> extensionType,
            String name,
            Object params
    ) {

        Objects.requireNonNull(
                extensionType,
                "extensionType"
        );

        return execute(
                extensionType.getName(),
                name,
                params
        );
    }

    /**
     * 获取 Extension 数量。
     *
     * @return Extension 数量
     */
    public int count() {
        return extensions.size();
    }

    /**
     * 获取指定插件注册的 Extension 数量。
     *
     * @param pluginId 插件 ID
     * @return 数量
     */
    public int countByPlugin(
            String pluginId
    ) {

        requirePluginId(pluginId);

        int count = 0;

        for (ExtensionHolder holder : extensions.values()) {
            if (pluginId.equals(holder.pluginId)) {
                count++;
            }
        }

        return count;
    }

    /**
     * 获取插件状态。
     *
     * @param pluginId 插件 ID
     * @return 状态
     */
    public String getPluginState(
            String pluginId
    ) {

        requirePluginId(pluginId);

        PluginState state =
                pluginStates.get(pluginId);

        return state == null
                ? null
                : state.name();
    }

    /**
     * 关闭插件。
     *
     * <p>
     * 关闭后拒绝新的 Extension 调用，
     * 并等待已经开始的调用完成。
     * </p>
     *
     * @param pluginId 插件 ID
     */
    public void closePlugin(
            String pluginId
    ) {

        requirePluginId(pluginId);

        lifecycleLock.writeLock().lock();

        try {

            PluginState state =
                    pluginStates.get(pluginId);

            if (state == null) {
                return;
            }

            if (state == PluginState.CLOSED) {
                return;
            }

            if (state == PluginState.CLOSING) {
                return;
            }

            pluginStates.put(
                    pluginId,
                    PluginState.CLOSING
            );

        } finally {
            lifecycleLock.writeLock().unlock();
        }

        AtomicInteger counter =
                pluginInvocations.get(pluginId);

        if (counter != null) {
            waitForInvocations(
                    pluginId,
                    counter
            );
        }

        lifecycleLock.writeLock().lock();

        try {
            pluginStates.put(
                    pluginId,
                    PluginState.CLOSED
            );
        } finally {
            lifecycleLock.writeLock().unlock();
        }
    }

    /**
     * 注销插件的所有 Extension。
     *
     * @param pluginId 插件 ID
     */
    public void unregisterPlugin(
            String pluginId
    ) {

        requirePluginId(pluginId);

        lifecycleLock.writeLock().lock();

        try {

            List<ExtensionKey> keys =
                    new ArrayList<>();

            for (Map.Entry<ExtensionKey, ExtensionHolder> entry
                    : extensions.entrySet()) {

                if (pluginId.equals(
                        entry.getValue().pluginId
                )) {
                    keys.add(entry.getKey());
                }
            }

            for (ExtensionKey key : keys) {
                extensions.remove(key);
            }

            pluginStates.remove(pluginId);
            pluginInvocations.remove(pluginId);

        } finally {
            lifecycleLock.writeLock().unlock();
        }
    }

    /**
     * 调用具体 Extension。
     */
    private PluginExtensionResult invoke(
            ExtensionHolder holder,
            Object params
    ) {

        PluginExtension extension =
                holder.pluginExtension;

        Type requestType = extension.requestType();
        Type responseType = extension.responseType();

        if (requestType == null || responseType == null) {
            throw new IllegalStateException(
                    "Extension 必须声明 requestType 和 responseType: "
                            + holder.extensionType.getName()
                            + "/"
                            + holder.name
            );
        }

        Object request =
                convertRequest(
                        params,
                        requestType
                );

        Object response;

        try {
            response =
                    extension.execute(request);
        } catch (Throwable throwable) {
            throw new IllegalStateException(
                    "Extension 执行失败: "
                            + holder.extensionType.getName()
                            + "/"
                            + holder.name,
                    throwable
            );
        }

        PluginExtensionResult result =
                new PluginExtensionResult();

        result.setExtensionId(
                holder.extensionType.getName()
        );

        result.setName(holder.name);

        if (response == null) {
            result.setResultJson(null);
        } else {
            if (responseType instanceof Class<?> expectedType
                    && !expectedType.isInstance(response)) {
                throw new IllegalStateException(
                        "Extension 返回值类型错误。"
                                + "expected="
                                + expectedType.getName()
                                + ", actual="
                                + response.getClass().getName()
                );
            }

            result.setResultType(responseType.getTypeName());
            result.setResultJson(JSON.toJSONString(response));
        }

        return result;
    }

    /**
     * 转换请求参数。
     */
    private Object convertRequest(
            Object params,
            Type requestType
    ) {
        if (params == null) return null;

        if (requestType instanceof Class<?> requestClass
                && requestClass.isInstance(params)) {
            return params;
        }

        return JSON.parseObject(
                JSON.toJSONString(params),
                requestType
        );
    }

    /**
     * 等待插件正在执行的调用结束。
     */
    private void waitForInvocations(
            String pluginId,
            AtomicInteger counter
    ) {

        long deadline =
                System.nanoTime()
                        + TimeUnit.SECONDS.toNanos(30);

        while (counter.get() > 0) {

            if (System.nanoTime() >= deadline) {
                throw new IllegalStateException(
                        "等待插件 Extension 调用结束超时: "
                                + pluginId
                                + ", invocations="
                                + counter.get()
                );
            }

            Thread.yield();
        }
    }

    private static void requirePluginId(
            String pluginId
    ) {

        if (pluginId == null || pluginId.isBlank()) {
            throw new IllegalArgumentException(
                    "pluginId 不能为空"
            );
        }
    }

    private static void requireExtensionId(
            String extensionId
    ) {

        if (extensionId == null
                || extensionId.isBlank()) {

            throw new IllegalArgumentException(
                    "extensionId 不能为空"
            );
        }
    }

    private static void requireName(
            String name
    ) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "name 不能为空"
            );
        }
    }
}