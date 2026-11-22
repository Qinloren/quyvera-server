package com.zeeyeh.quyvera.plugin.maven.runtime;

import com.zeeyeh.quyvera.plugin.sdk.plugin.AbstractPlugin;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * @author Qinloren
 * @date 2026/11/18 14:14
 */
public final class DevelopmentPluginTestContext
        implements AutoCloseable {

    private final DevelopmentPluginManager pluginManager;

    private boolean started;

    private DevelopmentPluginTestContext(
            DevelopmentPluginManager pluginManager
    ) {
        this.pluginManager = Objects.requireNonNull(
                pluginManager,
                "pluginManager"
        );
    }

    /**
     * 创建测试上下文。
     *
     * @param classesDirectory 插件编译输出目录，例如 target/classes
     * @param runtimeDirectory 插件运行数据目录
     * @param dependencyPaths  插件依赖路径
     * @return 测试上下文
     */
    public static DevelopmentPluginTestContext create(
            Path classesDirectory,
            Path runtimeDirectory,
            List<Path> dependencyPaths
    ) {
        DevelopmentPluginManager manager =
                new DevelopmentPluginManager(
                        classesDirectory,
                        runtimeDirectory,
                        dependencyPaths
                );

        return new DevelopmentPluginTestContext(manager);
    }

    /**
     * 创建测试上下文并立即启动插件。
     *
     * @param classesDirectory 插件编译输出目录
     * @param runtimeDirectory 插件运行数据目录
     * @param dependencyPaths  插件依赖路径
     * @return 已启动的测试上下文
     */
    public static DevelopmentPluginTestContext start(
            Path classesDirectory,
            Path runtimeDirectory,
            List<Path> dependencyPaths
    ) throws Exception {

        DevelopmentPluginTestContext context =
                create(
                        classesDirectory,
                        runtimeDirectory,
                        dependencyPaths
                );

        try {
            context.start();
            return context;
        } catch (Exception e) {
            try {
                context.close();
            } catch (Exception closeException) {
                e.addSuppressed(closeException);
            }

            throw e;
        }
    }

    /**
     * 启动插件。
     */
    public void start() throws Exception {
        if (started) {
            return;
        }

        pluginManager.start();
        started = true;
    }

    /**
     * 热重载插件。
     */
    public void reload() throws Exception {
        ensureStarted();

        pluginManager.reload();
    }

    /**
     * 停止插件。
     */
    public void stop() throws Exception {
        if (!started) {
            return;
        }

        try {
            pluginManager.stop();
        } finally {
            started = false;
        }
    }

    /**
     * 获取 Extension 测试入口。
     *
     * @return Extension 管理器
     */
    public DevelopmentPluginExtensionManager extensions() {
        ensureStarted();

        return pluginManager.getExtensionManager();
    }

    /**
     * 获取当前插件运行时。
     *
     * @return 插件运行时
     */
    public DevelopmentPluginRuntime runtime() {
        ensureStarted();

        return pluginManager.getRuntime();
    }

    /**
     * 获取底层插件管理器。
     *
     * <p>
     * 一般测试代码不需要直接使用该方法。
     * </p>
     *
     * @return 插件管理器
     */
    public DevelopmentPluginManager pluginManager() {
        return pluginManager;
    }

    /**
     * 获取当前插件实例。
     *
     * @return 插件实例
     */
    public AbstractPlugin plugin() {
        return runtime().getPlugin();
    }

    /**
     * 判断插件是否正在运行。
     *
     * @return 是否运行
     */
    public boolean isRunning() {
        return started && pluginManager.isRunning();
    }

    private void ensureStarted() {
        if (!started || !pluginManager.isRunning()) {
            throw new IllegalStateException(
                    "Development plugin is not running"
            );
        }
    }

    /**
     * 关闭测试上下文。
     */
    @Override
    public void close() throws Exception {
        stop();
    }
}