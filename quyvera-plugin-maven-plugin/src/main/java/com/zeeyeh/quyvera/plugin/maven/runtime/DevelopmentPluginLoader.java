package com.zeeyeh.quyvera.plugin.maven.runtime;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.zeeyeh.quyvera.plugin.sdk.model.entity.PluginMeta;
import com.zeeyeh.quyvera.plugin.sdk.plugin.AbstractPlugin;

import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Qinloren
 * @date 2026/11/18 11:29
 */
public final class DevelopmentPluginLoader {

    private final DevelopmentPluginExtensionManager extensionManager;
    private final DevelopmentPluginServiceInvoker serviceInvoker;

    public DevelopmentPluginLoader(
            DevelopmentPluginExtensionManager extensionManager,
            DevelopmentPluginServiceInvoker serviceInvoker
    ) {
        this.extensionManager = extensionManager;
        this.serviceInvoker = serviceInvoker;
    }

    /**
     * 加载插件。
     */
    public DevelopmentPluginRuntime load(
            Path classesDirectory,
            Path runtimeDirectory,
            List<Path> dependencyPaths
    ) throws Exception {

        if (!Files.isDirectory(classesDirectory)) {
            throw new IllegalArgumentException(
                    "插件编译目录不存在: " + classesDirectory
            );
        }

        Path metadataFile = classesDirectory.resolve("plugin.json");

        if (!Files.isRegularFile(metadataFile)) {
            throw new IllegalStateException(
                    "找不到插件描述文件: " + metadataFile
            );
        }

        Files.createDirectories(runtimeDirectory);

        byte[] metadataBytes = Files.readAllBytes(metadataFile);

        PluginMeta metadata = new PluginMeta(metadataBytes);

        JSONObject metadataJson = JSON.parseObject(metadataBytes);

        String mainClassName = metadataJson.getString("main");

        if (mainClassName == null || mainClassName.isBlank()) {
            throw new IllegalStateException(
                    "plugin.json 未配置插件主类 main"
            );
        }

        /*
         * 构建插件 ClassLoader URLs。
         */
        List<URL> urls = new ArrayList<>();

        urls.add(classesDirectory.toUri().toURL());

        if (dependencyPaths != null) {
            for (Path dependencyPath : dependencyPaths) {
                if (Files.exists(dependencyPath)) {
                    urls.add(dependencyPath.toUri().toURL());
                }
            }
        }

        DevelopmentPluginClassLoader classLoader =
                new DevelopmentPluginClassLoader(
                        urls.toArray(URL[]::new),
                        AbstractPlugin.class.getClassLoader()
                );

        AbstractPlugin plugin = null;

        String pluginId = null;

        boolean initialized = false;
        DevelopmentPluginEventRegistry eventRegistry = null;

        try {
            /*
             * 加载插件主类。
             */
            Class<?> mainClass = Class.forName(
                    mainClassName,
                    true,
                    classLoader
            );

            Class<? extends AbstractPlugin> pluginClass =
                    mainClass.asSubclass(AbstractPlugin.class);

            /*
             * 插件主类必须具有 File 构造器。
             */
            plugin = pluginClass
                    .getConstructor(File.class)
                    .newInstance(runtimeDirectory.toFile());

            plugin.attachMeta(metadata);

            pluginId = plugin.pluginName();

            if (pluginId == null || pluginId.isBlank()) {
                throw new IllegalStateException(
                        "插件 pluginName() 不能为空"
                );
            }

            /*
             * 开启当前插件的扩展注册状态。
             */
            extensionManager.openPlugin(pluginId);

            /*
             * 注入 ExtensionRegistry。
             *
             * 必须在 init() 和 load() 之前完成。
             */
            DevelopmentPluginExtensionRegistry extensionRegistry =
                    new DevelopmentPluginExtensionRegistry(
                            pluginId,
                            extensionManager
                    );

            plugin.attachExtensionRegistry(extensionRegistry);

            /* 开发环境事件注册器必须在 init/load 前注入。 */
            eventRegistry = new DevelopmentPluginEventRegistry();
            plugin.attachEventRegistry(eventRegistry);

            /* 注入开发模式宿主服务调用器，必须早于 init/load。 */
            plugin.attachServiceInvoker(serviceInvoker);

            /*
             * 执行插件生命周期。
             */
            plugin.init();

            initialized = true;

            plugin.load();

            /*
             * 创建运行实例。
             */
            DevelopmentPluginRuntime runtime =
                    new DevelopmentPluginRuntime(
                            pluginId,
                            classesDirectory,
                            runtimeDirectory,
                            classLoader,
                            plugin
                    );

            runtime.setExtensionRegistry(extensionRegistry);
            runtime.setEventRegistry(eventRegistry);
            runtime.markLoaded();

            return runtime;

        } catch (Throwable throwable) {

            /*
             * 插件启动失败时执行回滚。
             */
            if (plugin != null && initialized) {
                try {
                    plugin.unload();
                } catch (Throwable unloadException) {
                    throwable.addSuppressed(unloadException);
                }
            }

            if (eventRegistry != null) {
                try { eventRegistry.close(); } catch (Throwable closeException) { throwable.addSuppressed(closeException); }
            }

            if (pluginId != null) {
                try {
                    extensionManager.closePlugin(pluginId);
                } catch (Throwable closeException) {
                    throwable.addSuppressed(closeException);
                }

                try {
                    extensionManager.unregisterPlugin(pluginId);
                } catch (Throwable unregisterException) {
                    throwable.addSuppressed(unregisterException);
                }
            }

            try {
                classLoader.close();
            } catch (Throwable closeException) {
                throwable.addSuppressed(closeException);
            }

            if (throwable instanceof Exception exception) {
                throw exception;
            }

            if (throwable instanceof Error error) {
                throw error;
            }

            throw new RuntimeException(throwable);
        }
    }

    /**
     * 卸载插件。
     */
    public void unload(
            DevelopmentPluginRuntime runtime
    ) throws Exception {

        if (runtime == null || !runtime.isLoaded()) {
            return;
        }

        String pluginId = runtime.getPluginId();

        Throwable failure = null;

        /*
         * 1. 拒绝新的扩展调用，并等待正在执行的调用结束。
         */
        try {
            extensionManager.closePlugin(pluginId);
        } catch (Throwable throwable) {
            failure = throwable;
        }

        /* 事件注册器先停止接收新事件并释放监听器。 */
        try {
            if (runtime.getEventRegistry() != null) runtime.getEventRegistry().close();
        } catch (Throwable throwable) {
            if (failure == null) failure = throwable; else failure.addSuppressed(throwable);
        }

        /*
         * 2. 执行插件卸载生命周期。
         */
        try {
            runtime.getPlugin().unload();
        } catch (Throwable throwable) {
            if (failure == null) {
                failure = throwable;
            } else {
                failure.addSuppressed(throwable);
            }
        }

        /*
         * 3. 注销插件扩展。
         */
        try {
            extensionManager.unregisterPlugin(pluginId);
        } catch (Throwable throwable) {
            if (failure == null) {
                failure = throwable;
            } else {
                failure.addSuppressed(throwable);
            }
        }

        /*
         * 4. 清理运行状态。
         */
        runtime.setExtensionRegistry(null);
        runtime.setEventRegistry(null);
        runtime.markUnloaded();

        /*
         * 5. 关闭插件 ClassLoader。
         */
        try {
            runtime.getClassLoader().close();
        } catch (Throwable throwable) {
            if (failure == null) {
                failure = throwable;
            } else {
                failure.addSuppressed(throwable);
            }
        }

        if (failure instanceof Exception exception) {
            throw exception;
        }

        if (failure instanceof Error error) {
            throw error;
        }
    }
}