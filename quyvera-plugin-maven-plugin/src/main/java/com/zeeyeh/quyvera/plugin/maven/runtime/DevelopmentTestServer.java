package com.zeeyeh.quyvera.plugin.maven.runtime;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.extension.PluginExtensionResult;
import com.zeeyeh.quyvera.plugin.sdk.event.Listener;
import lombok.Getter;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Localhost-only JSON-line test endpoint for the currently running plugin instance. */
public final class DevelopmentTestServer implements AutoCloseable {
    public static final int DEFAULT_PORT = 28765;

    private final DevelopmentPluginManager pluginManager;
    private final int requestedPort;
    private final Path configFile;
    private final String token = createToken();
    private final ExecutorService executor = Executors.newCachedThreadPool(r -> {
        Thread thread = new Thread(r, "quyvera-dev-test");
        thread.setDaemon(true);
        return thread;
    });

    @Getter private volatile int port;
    @Getter private volatile boolean running;
    private volatile ServerSocket serverSocket;
    private final Set<Socket> clientSockets = ConcurrentHashMap.newKeySet();

    public DevelopmentTestServer(DevelopmentPluginManager pluginManager, Path configFile) {
        this(pluginManager, 0, configFile);
    }

    public DevelopmentTestServer(DevelopmentPluginManager pluginManager, int port, Path configFile) {
        if (pluginManager == null) throw new IllegalArgumentException("pluginManager 不能为空");
        if (port < 0 || port > 65535) throw new IllegalArgumentException("非法测试服务端口: " + port);
        this.pluginManager = pluginManager;
        this.requestedPort = port;
        this.configFile = configFile;
    }

    public synchronized void start() throws IOException {
        if (running) return;
        ServerSocket socket = new ServerSocket(requestedPort, 50, InetAddress.getByName("127.0.0.1"));
        serverSocket = socket;
        port = socket.getLocalPort();
        running = true;
        writeConfig();
        executor.submit(this::acceptLoop);
        System.out.println("[Quyvera Dev] Test server started. Host: 127.0.0.1, Port: " + port);
        System.out.println("[Quyvera Dev] Test config: " + configFile);
    }

    private void writeConfig() throws IOException {
        if (configFile == null) return;
        Path parent = configFile.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("host", "127.0.0.1");
        config.put("port", port);
        config.put("token", token);
        config.put("pluginName", pluginManager.getRuntime().getPlugin().pluginName());
        Files.writeString(configFile, JSON.toJSONString(config), StandardCharsets.UTF_8);
    }

    private void acceptLoop() {
        while (running) {
            try {
                Socket socket = serverSocket.accept();
                socket.setKeepAlive(true);
                clientSockets.add(socket);
                executor.submit(() -> handleConnection(socket));
            } catch (IOException e) {
                if (running) System.err.println("[Quyvera Dev] Test server accept failed: " + e.getMessage());
            }
        }
    }

    private void handleConnection(Socket socket) {
        ConnectionSession session = null;
        try (socket;
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {
            session = new ConnectionSession(writer);
            String line;
            while (running && (line = reader.readLine()) != null) {
                JSONObject request;
                try {
                    request = JSON.parseObject(line);
                    if (request == null) throw new IllegalArgumentException("请求 JSON 不能为空");
                    if (!token.equals(request.getString("token"))) {
                        session.send(error("测试连接认证失败"));
                        break;
                    }
                    String response = handleRequest(request, session);
                    if (response != null) session.send(response);
                } catch (Throwable error) {
                    session.send(error(error));
                }
            }
        } catch (IOException e) {
            if (running) System.err.println("[Quyvera Dev] Test connection closed: " + e.getMessage());
        } finally {
            if (session != null) session.closeSubscriptions();
            clientSockets.remove(socket);
        }
    }

    private String handleRequest(JSONObject request, ConnectionSession session) {
        String type = request.getString("type");
        if (type == null) return error("请求缺少 type");
        return switch (type) {
            case "runtime.status" -> success(runtimeStatus());
            case "extension.invoke" -> invokeExtension(request);
            case "service.register" -> registerService(request);
            case "service.unregister" -> unregisterService(request);
            case "service.clear" -> { pluginManager.getServiceInvoker().clear(); yield success(Map.of()); }
            case "event.publish" -> publishEvent(request);
            case "event.subscribe" -> subscribeEvent(request, session);
            case "event.unsubscribe" -> unsubscribeEvent(request, session);
            case "event.clear" -> { session.closeSubscriptions(); yield success(Map.of()); }
            default -> error("未知测试请求类型: " + type);
        };
    }

    private Map<String, Object> runtimeStatus() {
        Map<String, Object> result = new LinkedHashMap<>();
        DevelopmentPluginRuntime runtime = pluginManager.getRuntime();
        result.put("running", runtime != null && runtime.isLoaded());
        if (runtime != null && runtime.isLoaded()) result.put("pluginName", runtime.getPlugin().pluginName());
        return result;
    }

    private String registerService(JSONObject request) {
        try {
            String api = required(request, "api");
            String host = required(request, "callbackHost");
            int port = request.getIntValue("callbackPort");
            String callbackToken = required(request, "callbackToken");
            pluginManager.getServiceInvoker().register(api, host, port, callbackToken);
            return success(Map.of("registered", true, "api", api));
        } catch (Throwable throwable) {
            return error(rootMessage(throwable));
        }
    }

    private String unregisterService(JSONObject request) {
        String api = required(request, "api");
        pluginManager.getServiceInvoker().unregister(api);
        return success(Map.of("unregistered", true, "api", api));
    }

    private String invokeExtension(JSONObject request) {
        try {
            String extensionId = required(request, "extensionId");
            String name = required(request, "name");
            Object params = request.get("params");
            PluginExtensionResult result = pluginManager.getExtensionManager().execute(extensionId, name, params);
            Object value = result == null || result.getResultJson() == null ? null : JSON.parse(result.getResultJson());
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("result", value);
            return success(payload);
        } catch (Throwable throwable) {
            return error(rootMessage(throwable));
        }
    }

    private String publishEvent(JSONObject request) {
        try {
            DevelopmentPluginRuntime runtime = requireRuntime();
            String eventClassName = required(request, "eventClass");
            Class<?> rawClass = Class.forName(eventClassName, true, runtime.getClassLoader());
            Class<? extends Event> eventClass = rawClass.asSubclass(Event.class);
            String eventJson = request.getString("event");
            Event event = JSON.parseObject(eventJson, eventClass);
            runtime.getEventRegistry().callEvent(event);
            return success(Map.of("published", true));
        } catch (Throwable throwable) {
            return error(rootMessage(throwable));
        }
    }

    private String subscribeEvent(JSONObject request, ConnectionSession session) {
        try {
            DevelopmentPluginRuntime runtime = requireRuntime();
            String id = required(request, "subscriptionId");
            String eventClassName = required(request, "eventClass");
            Class<?> rawClass = Class.forName(eventClassName, true, runtime.getClassLoader());
            Class<? extends Event> eventClass = rawClass.asSubclass(Event.class);
            Listener<Event> listener = new Listener<>() {
                @Override public void on(Event event) {
                    Map<String, Object> message = new LinkedHashMap<>();
                    message.put("type", "event");
                    message.put("subscriptionId", id);
                    message.put("event", JSON.parseObject(JSON.toJSONString(event)));
                    session.send(JSON.toJSONString(message));
                }
            };
            registerListener(runtime.getEventRegistry(), eventClass, listener);
            session.addSubscription(id, runtime.getEventRegistry(), eventClass, listener);
            session.send(success(Map.of("subscriptionId", id)));
            return null;
        } catch (Throwable throwable) {
            return error(rootMessage(throwable));
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerListener(DevelopmentPluginEventRegistry registry, Class<? extends Event> type, Listener<Event> listener) {
        registry.register((Class) type, (Listener) listener);
    }

    private String unsubscribeEvent(JSONObject request, ConnectionSession session) {
        String id = request.getString("subscriptionId");
        session.removeSubscription(id);
        return success(Map.of("unsubscribed", true));
    }

    private DevelopmentPluginRuntime requireRuntime() {
        DevelopmentPluginRuntime runtime = pluginManager.getRuntime();
        if (runtime == null || !runtime.isLoaded()) throw new IllegalStateException("当前没有已加载的插件");
        return runtime;
    }

    private static String required(JSONObject json, String key) {
        String value = json.getString(key);
        if (value == null || value.isBlank()) throw new IllegalArgumentException(key + " 不能为空");
        return value;
    }

    private static String success(Object data) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("success", true);
        if (data instanceof Map<?, ?> map) result.putAll((Map<String, Object>) map);
        else result.put("data", data);
        return JSON.toJSONString(result);
    }

    private static String error(Throwable throwable) { return error(rootMessage(throwable)); }
    private static String error(String message) { return JSON.toJSONString(Map.of("success", false, "message", message == null ? "未知错误" : message)); }
    private static String rootMessage(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null && current.getCause() != current) current = current.getCause();
        String message = current.getMessage();
        return message == null || message.isBlank() ? current.getClass().getName() : message;
    }
    private static String createToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Override public synchronized void close() {
        if (!running) return;
        running = false;
        ServerSocket socket = serverSocket;
        serverSocket = null;
        if (socket != null) try { socket.close(); } catch (IOException ignored) { }
        for (Socket client : clientSockets) try { client.close(); } catch (IOException ignored) { }
        clientSockets.clear();
        pluginManager.getServiceInvoker().clear();
        executor.shutdownNow();
        if (configFile != null) try { Files.deleteIfExists(configFile); } catch (IOException ignored) { }
        System.out.println("[Quyvera Dev] Test server stopped.");
    }

    private static final class ConnectionSession {
        private final BufferedWriter writer;
        private final Map<String, Subscription> subscriptions = new ConcurrentHashMap<>();
        private ConnectionSession(BufferedWriter writer) { this.writer = writer; }
        private synchronized void send(String message) {
            try { writer.write(message); writer.newLine(); writer.flush(); }
            catch (IOException ignored) { }
        }
        private void addSubscription(String id, DevelopmentPluginEventRegistry registry, Class<? extends Event> type, Listener<Event> listener) {
            Subscription subscription = new Subscription(registry, type, listener);
            Subscription previous = subscriptions.put(id, subscription);
            if (previous != null) previous.remove();
        }
        private void removeSubscription(String id) {
            Subscription subscription = subscriptions.remove(id);
            if (subscription != null) subscription.remove();
        }
        private void closeSubscriptions() {
            subscriptions.values().forEach(Subscription::remove);
            subscriptions.clear();
        }
    }

    private record Subscription(DevelopmentPluginEventRegistry registry, Class<? extends Event> type, Listener<Event> listener) {
        @SuppressWarnings({"unchecked", "rawtypes"}) private void remove() { registry.unregister((Class) type, (Listener) listener); }
    }
}
