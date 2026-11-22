package com.zeeyeh.quyvera.plugin.maven.runtime;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @author Qinloren
 * @date 2026/11/18 11:17
 */
public final class DevelopmentRuntimeMain {

    private DevelopmentRuntimeMain() {
    }

    public static void main(String[] args) {

        System.out.println(
                "========================================"
        );

        System.out.println(
                "     Quyvera Plugin Development"
        );

        System.out.println(
                "========================================"
        );

        if (args.length < 4) {

            System.err.println(
                    "[Quyvera Dev] Invalid arguments."
            );

            System.err.println(
                    "[Quyvera Dev] Expected:"
                            + " <projectDirectory>"
                            + " <classesDirectory>"
                            + " <runtimeDirectory>"
                            + " <pidFile>"
                            + " [dependencyClasspath]"
            );

            System.exit(1);

            return;
        }

        Path projectDirectory =
                Paths.get(args[0])
                        .toAbsolutePath()
                        .normalize();

        Path classesDirectory =
                Paths.get(args[1])
                        .toAbsolutePath()
                        .normalize();

        Path runtimeDirectory =
                Paths.get(args[2])
                        .toAbsolutePath()
                        .normalize();

        Path pidFile =
                Paths.get(args[3])
                        .toAbsolutePath()
                        .normalize();

        String dependencyClasspath =
                args.length >= 5
                        ? args[4]
                        : "";

        System.out.println(
                "[Quyvera Dev] Project: "
                        + projectDirectory
        );

        System.out.println(
                "[Quyvera Dev] Classes: "
                        + classesDirectory
        );

        System.out.println(
                "[Quyvera Dev] Runtime: "
                        + runtimeDirectory
        );

        /*
         * 将 Maven 传递过来的插件依赖 classpath
         * 转换为 Path 列表。
         */
        List<Path> dependencyPaths =
                parseDependencyClasspath(
                        dependencyClasspath
                );

        /*
         * 创建插件管理器。
         */
        DevelopmentPluginManager pluginManager =
                new DevelopmentPluginManager(
                        classesDirectory,
                        runtimeDirectory,
                        dependencyPaths
                );

        /*
         * Runtime 生命周期控制。
         */
        CountDownLatch shutdownLatch =
                new CountDownLatch(1);

        AtomicBoolean shuttingDown =
                new AtomicBoolean(false);

        /*
         * 热加载文件监听器。
         */
        DevelopmentPluginWatcher watcher = null;
        DevelopmentTestServer testServer = null;

        try {

            /*
             * 启动插件。
             */
            System.out.println(
                    "[Quyvera Dev] Loading development plugin..."
            );

            pluginManager.start();

            System.out.println(
                    "[Quyvera Dev] Plugin loaded: "
                            + pluginManager
                            .getRuntime()
                            .getPluginId()
            );

            /*
             * 启动本机测试服务。IDEA/JUnit 通过 SDK 的 TCP 客户端
             * 连接这个 Runtime JVM，调用的始终是当前已加载的插件实例。
             */
            Path testConfigFile = projectDirectory
                    .resolve("target")
                    .resolve("quyvera")
                    .resolve("test-runtime.json");
            if (!testConfigFile.toFile().exists()) {
                System.out.println("[Quyvera Dev] Test config file does not exist.");
                return;
            }
            testServer = new DevelopmentTestServer(pluginManager, 0, testConfigFile);
            testServer.start();

            /*
             * 启动热加载监听器。
             */
            watcher =
                    new DevelopmentPluginWatcher(
                            pluginManager,
                            classesDirectory
                    );

            watcher.start();

            /*
             * 注册 JVM Shutdown Hook。
             *
             * IDEA 停止运行、
             * Ctrl+C、
             * kill 等情况下都会进入这里。
             */
            DevelopmentPluginWatcher finalWatcher =
                    watcher;
            DevelopmentTestServer finalTestServer = testServer;

            Runtime.getRuntime().addShutdownHook(
                    new Thread(
                            () -> {

                                if (!shuttingDown
                                        .compareAndSet(
                                                false,
                                                true
                                        )) {
                                    return;
                                }

                                System.out.println(
                                        "[Quyvera Dev] "
                                                + "Shutdown requested."
                                );

                                /*
                                 * 先关闭测试服务，阻止新测试请求进入。
                                 */
                                try {
                                    finalTestServer.close();
                                } catch (Throwable throwable) {
                                    System.err.println("[Quyvera Dev] Failed to stop test server.");
                                    throwable.printStackTrace(System.err);
                                }

                                /*
                                 * 再停止文件监听。
                                 */
                                try {

                                    finalWatcher.close();

                                } catch (Throwable throwable) {

                                    System.err.println(
                                            "[Quyvera Dev] "
                                                    + "Failed to stop "
                                                    + "file watcher."
                                    );

                                    throwable.printStackTrace(
                                            System.err
                                    );
                                }

                                /*
                                 * 再停止插件。
                                 */
                                try {

                                    pluginManager.stop();

                                } catch (Throwable throwable) {

                                    System.err.println(
                                            "[Quyvera Dev] "
                                                    + "Failed to stop "
                                                    + "plugin."
                                    );

                                    throwable.printStackTrace(
                                            System.err
                                    );
                                }

                                System.out.println(
                                        "[Quyvera Dev] "
                                                + "Development runtime stopped."
                                );
                            },
                            "quyvera-runtime-shutdown"
                    )
            );

            /*
             * 写入 PID。
             *
             * 注意：
             *
             * 这里必须使用当前 Runtime JVM 的 PID，
             * 不能使用 Maven JVM 的 PID。
             */
            writePidFile(
                    pidFile,
                    ProcessHandle.current().pid()
            );

            System.out.println(
                    "[Quyvera Dev] Development runtime is ready."
            );

            /*
             * Runtime JVM 保持运行。
             *
             * Watcher 本身是 daemon thread，
             * 因此必须让主线程保持存活。
             */
            shutdownLatch.await();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.err.println(
                    "[Quyvera Dev] Runtime interrupted."
            );

        } catch (Throwable throwable) {

            System.err.println(
                    "[Quyvera Dev] "
                            + "Development runtime failed."
            );

            throwable.printStackTrace(System.err);

            /*
             * 如果启动阶段失败，
             * 主动退出 Runtime JVM。
             */
            System.exit(1);

        } finally {

            /*
             * 正常情况下 JVM shutdown hook
             * 会负责 stop。
             *
             * 但是如果启动过程中发生异常，
             * shutdown hook 可能尚未安装，
             * 所以这里再做一次保险清理。
             */
            if (testServer != null) {
                try { testServer.close(); } catch (Throwable ignored) { }
            }

            if (watcher != null) {

                try {
                    watcher.close();
                } catch (Throwable ignored) {
                }
            }

            try {
                pluginManager.stop();
            } catch (Throwable ignored) {
            }

            deletePidFile(pidFile);
        }
    }

    /**
     * 解析插件依赖 classpath。
     *
     * <p>Maven Mojo 使用系统 path separator
     * 拼接依赖：</p>
     *
     * <pre>
     * Windows:
     * a.jar;b.jar;c.jar
     *
     * Linux/macOS:
     * a.jar:b.jar:c.jar
     * </pre>
     */
    private static List<Path> parseDependencyClasspath(
            String classpath
    ) {

        if (classpath == null
                || classpath.isBlank()) {

            return List.of();
        }

        String[] entries =
                classpath.split(
                        java.util.regex.Pattern.quote(
                                java.io.File.pathSeparator
                        )
                );

        List<Path> paths =
                new ArrayList<>();

        for (String entry : entries) {

            if (entry == null
                    || entry.isBlank()) {
                continue;
            }

            Path path =
                    Paths.get(entry)
                            .toAbsolutePath()
                            .normalize();

            paths.add(path);
        }

        return List.copyOf(paths);
    }

    /**
     * 写入 Runtime PID 文件。
     */
    private static void writePidFile(
            Path pidFile,
            long pid
    ) throws Exception {

        if (pidFile.getParent() != null) {

            java.nio.file.Files.createDirectories(
                    pidFile.getParent()
            );
        }

        java.nio.file.Files.writeString(
                pidFile,
                Long.toString(pid),
                java.nio.file.StandardOpenOption.CREATE,
                java.nio.file.StandardOpenOption.TRUNCATE_EXISTING,
                java.nio.file.StandardOpenOption.WRITE
        );

        System.out.println(
                "[Quyvera Dev] PID: "
                        + pid
        );

        System.out.println(
                "[Quyvera Dev] PID file: "
                        + pidFile
        );
    }

    /**
     * 删除 PID 文件。
     */
    private static void deletePidFile(
            Path pidFile
    ) {

        try {

            java.nio.file.Files.deleteIfExists(
                    pidFile
            );

        } catch (Exception e) {

            System.err.println(
                    "[Quyvera Dev] "
                            + "Failed to delete PID file: "
                            + pidFile
            );
        }
    }
}