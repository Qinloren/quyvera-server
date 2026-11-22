package com.zeeyeh.quyvera.plugin.maven.runtime;

import lombok.Getter;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author Qinloren
 * @date 2026/11/18 11:29
 */
public final class DevelopmentPluginManager {

    /**
     * 保护插件生命周期操作。
     *
     * <p>
     * start / stop / reload 三个操作不能并发执行。
     */
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * 开发模式 Extension 管理器。
     *
     * <p>
     * 可供开发宿主测试代码调用插件扩展。
     */
    @Getter
    private final DevelopmentPluginExtensionManager extensionManager;

    /**
     * 插件加载器。
     */
    private final DevelopmentPluginLoader pluginLoader;

    @Getter
    private final DevelopmentPluginServiceInvoker serviceInvoker;

    /**
     * 插件编译输出目录。
     */
    private final Path classesDirectory;

    /**
     * 插件运行数据目录。
     */
    private final Path runtimeDirectory;

    /**
     * 插件依赖路径。
     */
    private final List<Path> dependencyPaths;

    /**
     * 当前运行中的插件实例。
     * -- GETTER --
     *  获取当前插件运行实例。
     *  <p>
     *  如果当前没有插件运行，则返回 null。

     */
    @Getter
    private volatile DevelopmentPluginRuntime runtime;

    public DevelopmentPluginManager(
            Path classesDirectory,
            Path runtimeDirectory,
            List<Path> dependencyPaths
    ) {
        this.classesDirectory = classesDirectory;
        this.runtimeDirectory = runtimeDirectory;

        this.dependencyPaths = dependencyPaths == null
                ? List.of()
                : List.copyOf(dependencyPaths);

        this.extensionManager =
                new DevelopmentPluginExtensionManager();

        this.serviceInvoker = new DevelopmentPluginServiceInvoker();
        this.pluginLoader =
                new DevelopmentPluginLoader(extensionManager, serviceInvoker);
    }

    /**
     * 启动插件。
     *
     * <p>
     * 如果当前已经存在正在运行的插件，则拒绝重复启动。
     */
    public void start() throws Exception {
        lock.lock();

        try {
            DevelopmentPluginRuntime currentRuntime = runtime;

            if (currentRuntime != null && currentRuntime.isLoaded()) {
                throw new IllegalStateException(
                        "插件已经启动: " + currentRuntime.getPluginId()
                );
            }

            DevelopmentPluginRuntime newRuntime =
                    pluginLoader.load(
                            classesDirectory,
                            runtimeDirectory,
                            dependencyPaths
                    );

            runtime = newRuntime;
//
//            System.out.println(
//                    "[Quyvera Dev] Plugin loaded: "
//                            + newRuntime.getPluginId()
//            );

        } finally {
            lock.unlock();
        }
    }

    /**
     * 热重载插件。
     *
     * <p>
     * 流程：
     * <ol>
     *     <li>卸载旧插件</li>
     *     <li>关闭旧 ClassLoader</li>
     *     <li>重新读取 plugin.json</li>
     *     <li>重新创建 ClassLoader</li>
     *     <li>重新加载插件</li>
     * </ol>
     *
     * <p>
     * 因此修改插件源码并重新编译后，
     * 可以通过 reload() 加载最新的 target/classes。
     */
    public void reload() throws Exception {
        lock.lock();

        try {
            System.out.println(
                    "[Quyvera Dev] Reloading plugin..."
            );

            DevelopmentPluginRuntime oldRuntime = runtime;

            /*
             * 先清空当前运行状态。
             *
             * 这样即使后续 unload/load 出现异常，
             * 也不会让外部继续把旧 Runtime 当成正在运行。
             */
            runtime = null;

            /*
             * 卸载旧插件。
             */
            if (oldRuntime != null && oldRuntime.isLoaded()) {
                pluginLoader.unload(oldRuntime);
            }

            /*
             * 使用最新编译结果重新加载。
             */
            DevelopmentPluginRuntime newRuntime =
                    pluginLoader.load(
                            classesDirectory,
                            runtimeDirectory,
                            dependencyPaths
                    );

            runtime = newRuntime;

            System.out.println(
                    "[Quyvera Dev] Plugin reloaded: "
                            + newRuntime.getPluginId()
            );

        } finally {
            lock.unlock();
        }
    }

    /**
     * 停止当前插件。
     */
    public void stop() throws Exception {
        lock.lock();

        try {
            DevelopmentPluginRuntime currentRuntime = runtime;

            if (currentRuntime == null) {
                return;
            }

            System.out.println(
                    "[Quyvera Dev] Stopping plugin..."
            );

            /*
             * 先从当前运行状态中移除。
             */
            runtime = null;

            /*
             * 执行插件 unload 生命周期，
             * 注销扩展，
             * 关闭 ClassLoader。
             */
            pluginLoader.unload(currentRuntime);

            System.out.println(
                    "[Quyvera Dev] Plugin stopped."
            );

        } finally {
            lock.unlock();
        }
    }

    /**
     * 判断当前是否有插件正在运行。
     */
    public boolean isRunning() {
        DevelopmentPluginRuntime currentRuntime = runtime;

        return currentRuntime != null
                && currentRuntime.isLoaded();
    }

}