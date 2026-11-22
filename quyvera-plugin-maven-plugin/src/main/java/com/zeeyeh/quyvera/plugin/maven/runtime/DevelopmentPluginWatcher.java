package com.zeeyeh.quyvera.plugin.maven.runtime;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @author Qinloren
 * @date 2026/11/18 13:47
 */
public final class DevelopmentPluginWatcher implements AutoCloseable {

    /**
     * 文件变化后等待的安静时间。
     */
    private static final long DEBOUNCE_MILLIS = 1000L;

    /**
     * 两次文件快照之间的检查间隔。
     */
    private static final long STABILITY_CHECK_MILLIS = 500L;

    private final DevelopmentPluginManager pluginManager;

    private final Path classesDirectory;

    private final WatchService watchService;

    private final AtomicBoolean running = new AtomicBoolean(false);

    /**
     * 文件监听线程。
     */
    private Thread watcherThread;

    /**
     * 专门负责防抖和重载的单线程调度器。
     */
    private final ScheduledExecutorService reloadExecutor =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread thread = new Thread(
                        r,
                        "quyvera-plugin-reloader"
                );
                thread.setDaemon(true);
                return thread;
            });

    private final Object reloadLock = new Object();

    /**
     * 当前待执行的重载任务。
     */
    private ScheduledFuture<?> pendingReload;

    /**
     * 上一次文件快照。
     */
    private Map<Path, FileState> previousSnapshot;

    public DevelopmentPluginWatcher(
            DevelopmentPluginManager pluginManager,
            Path classesDirectory
    ) throws IOException {

        if (pluginManager == null) {
            throw new IllegalArgumentException(
                    "pluginManager cannot be null"
            );
        }

        if (classesDirectory == null) {
            throw new IllegalArgumentException(
                    "classesDirectory cannot be null"
            );
        }

        this.pluginManager = pluginManager;

        this.classesDirectory = classesDirectory
                .toAbsolutePath()
                .normalize();

        if (!Files.isDirectory(this.classesDirectory)) {
            throw new IllegalArgumentException(
                    "Plugin classes directory does not exist: "
                            + this.classesDirectory
            );
        }

        this.watchService = FileSystems.getDefault()
                .newWatchService();

        registerAllDirectories(this.classesDirectory);
    }

    /**
     * 启动监听。
     */
    public void start() {

        if (!running.compareAndSet(false, true)) {
            return;
        }

        watcherThread = new Thread(
                this::watchLoop,
                "quyvera-plugin-watcher"
        );

        watcherThread.setDaemon(true);
        watcherThread.start();

        System.out.println(
                "[Quyvera Dev] Development file watcher started."
        );

        System.out.println(
                "[Quyvera Dev] Watching: " + classesDirectory
        );
    }

    /**
     * 文件监听主循环。
     */
    private void watchLoop() {

        while (running.get()) {

            WatchKey key;

            try {
                key = watchService.take();

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;

            } catch (ClosedWatchServiceException e) {
                break;
            }

            Path directory = (Path) key.watchable();

            boolean changed = false;

            for (WatchEvent<?> event : key.pollEvents()) {

                WatchEvent.Kind<?> kind = event.kind();

                if (kind == StandardWatchEventKinds.OVERFLOW) {
                    changed = true;
                    continue;
                }

                if (kind != StandardWatchEventKinds.ENTRY_CREATE
                        && kind != StandardWatchEventKinds.ENTRY_MODIFY
                        && kind != StandardWatchEventKinds.ENTRY_DELETE) {
                    continue;
                }

                Object context = event.context();

                if (!(context instanceof Path relativePath)) {
                    continue;
                }

                Path changedPath = directory.resolve(relativePath);

                /*
                 * 新建目录时，递归注册它下面的目录。
                 */
                if (kind == StandardWatchEventKinds.ENTRY_CREATE
                        && Files.isDirectory(changedPath)) {

                    registerNewDirectory(changedPath);
                    continue;
                }

                changed = true;

                System.out.println(
                        "[Quyvera Dev] File changed: " + changedPath
                );
            }

            boolean valid = key.reset();

            if (changed) {
                scheduleReload();
            }

            if (!valid) {
                System.err.println(
                        "[Quyvera Dev] Watch key is no longer valid: "
                                + directory
                );
            }
        }

        System.out.println(
                "[Quyvera Dev] Development file watcher stopped."
        );
    }

    /**
     * 安排重载。
     * <p>
     * 每次收到新的文件变化，都取消之前的等待任务，
     * 重新开始计算防抖时间。
     */
    private void scheduleReload() {

        synchronized (reloadLock) {

            if (!running.get()) {
                return;
            }

            if (pendingReload != null) {
                pendingReload.cancel(false);
            }

            pendingReload = reloadExecutor.schedule(
                    this::checkFileStability,
                    DEBOUNCE_MILLIS,
                    TimeUnit.MILLISECONDS
            );
        }
    }

    /**
     * 检查编译结果是否稳定。
     */
    private void checkFileStability() {

        if (!running.get()) {
            return;
        }

        try {

            Map<Path, FileState> currentSnapshot =
                    createSnapshot();

            synchronized (reloadLock) {

                if (!running.get()) {
                    return;
                }

                /*
                 * 第一次检查只记录快照。
                 */
                if (previousSnapshot == null) {

                    previousSnapshot = currentSnapshot;

                    scheduleStabilityCheck();

                    return;
                }

                /*
                 * 文件仍然发生变化，更新快照并继续等待。
                 */
                if (!previousSnapshot.equals(currentSnapshot)) {

                    previousSnapshot = currentSnapshot;

                    scheduleStabilityCheck();

                    return;
                }

                /*
                 * 连续两次快照完全一致。
                 *
                 * 认为本轮编译已经稳定。
                 */
                previousSnapshot = null;
                pendingReload = null;
            }

            reloadPlugin();

        } catch (Exception e) {

            System.err.println(
                    "[Quyvera Dev] Failed to check file stability."
            );

            e.printStackTrace(System.err);

            synchronized (reloadLock) {
                previousSnapshot = null;
                pendingReload = null;
            }
        }
    }

    /**
     * 安排下一次稳定性检查。
     */
    private void scheduleStabilityCheck() {

        if (!running.get()) {
            return;
        }

        pendingReload = reloadExecutor.schedule(
                this::checkFileStability,
                STABILITY_CHECK_MILLIS,
                TimeUnit.MILLISECONDS
        );
    }

    /**
     * 创建 classesDirectory 的文件快照。
     * <p>
     * 只记录普通文件：
     * - 相对路径
     * - 文件大小
     * - 最后修改时间
     */
    private Map<Path, FileState> createSnapshot()
            throws IOException {

        Map<Path, FileState> snapshot = new HashMap<>();

        if (!Files.isDirectory(classesDirectory)) {
            return snapshot;
        }

        try (var stream = Files.walk(classesDirectory)) {

            stream.filter(Files::isRegularFile)
                    .forEach(file -> {

                        try {

                            Path relativePath =
                                    classesDirectory.relativize(file);

                            FileState state = new FileState(
                                    Files.size(file),
                                    Files.getLastModifiedTime(file)
                                            .toMillis()
                            );

                            snapshot.put(relativePath, state);

                        } catch (IOException e) {

                            throw new SnapshotException(e);
                        }
                    });

        } catch (SnapshotException e) {

            throw e.getIOException();
        }

        return snapshot;
    }

    /**
     * 执行插件热重载。
     */
    private void reloadPlugin() {

        if (!running.get()) {
            return;
        }

        if (!Files.isDirectory(classesDirectory)) {
            System.err.println(
                    "[Quyvera Dev] Classes directory does not exist."
            );
            return;
        }

        if (!pluginManager.isRunning()) {
            return;
        }

        System.out.println(
                "[Quyvera Dev] Compilation changes are stable."
        );

        System.out.println(
                "[Quyvera Dev] Reloading plugin..."
        );

        try {

            pluginManager.reload();

            System.out.println(
                    "[Quyvera Dev] Plugin reload completed."
            );

        } catch (Exception e) {

            System.err.println(
                    "[Quyvera Dev] Plugin reload failed."
            );

            e.printStackTrace(System.err);
        }
    }

    /**
     * 递归注册目录。
     */
    private void registerAllDirectories(Path root)
            throws IOException {

        try (var stream = Files.walk(root)) {

            for (Path directory : stream
                    .filter(Files::isDirectory)
                    .toList()) {

                registerDirectory(directory);
            }
        }
    }

    /**
     * 注册单个目录。
     */
    private void registerDirectory(Path directory)
            throws IOException {

        directory.register(
                watchService,
                StandardWatchEventKinds.ENTRY_CREATE,
                StandardWatchEventKinds.ENTRY_MODIFY,
                StandardWatchEventKinds.ENTRY_DELETE
        );
    }

    /**
     * 注册新创建的目录。
     */
    private void registerNewDirectory(Path directory) {

        if (!running.get() || !Files.isDirectory(directory)) {
            return;
        }

        try {

            registerAllDirectories(directory);

            System.out.println(
                    "[Quyvera Dev] Watching new directory: "
                            + directory
            );

        } catch (IOException e) {

            System.err.println(
                    "[Quyvera Dev] Failed to watch directory: "
                            + directory
            );

            e.printStackTrace(System.err);
        }
    }

    /**
     * 关闭监听器。
     */
    @Override
    public void close() {

        if (!running.compareAndSet(true, false)) {
            return;
        }

        System.out.println(
                "[Quyvera Dev] Stopping development file watcher..."
        );

        synchronized (reloadLock) {

            if (pendingReload != null) {
                pendingReload.cancel(true);
                pendingReload = null;
            }

            previousSnapshot = null;
        }

        reloadExecutor.shutdownNow();

        try {
            watchService.close();
        } catch (IOException e) {
            System.err.println(
                    "[Quyvera Dev] Failed to close WatchService."
            );
            e.printStackTrace(System.err);
        }

        if (watcherThread != null) {
            watcherThread.interrupt();
        }

        System.out.println(
                "[Quyvera Dev] Development file watcher stopped."
        );
    }

    /**
     * 文件状态。
     */
    private record FileState(
            long size,
            long lastModified
    ) {
    }

    /**
     * 快照读取异常包装。
     */
    private static final class SnapshotException
            extends RuntimeException {

        private final IOException ioException;

        private SnapshotException(IOException cause) {
            super(cause);
            this.ioException = cause;
        }

        private IOException getIOException() {
            return ioException;
        }
    }
}