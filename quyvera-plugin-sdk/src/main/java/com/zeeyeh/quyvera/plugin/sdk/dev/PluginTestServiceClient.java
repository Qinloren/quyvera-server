package com.zeeyeh.quyvera.plugin.sdk.dev;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;

/** JUnit-side mock service registry. Runtime invokes registered handlers over a reverse TCP channel. */
public final class PluginTestServiceClient implements AutoCloseable {
    private final PluginTestConnection connection;
    private final CallbackServer callbackServer = new CallbackServer();
    private final Map<String, Function<Map<String, Object>, ?>> handlers = new ConcurrentHashMap<>();

    PluginTestServiceClient(PluginTestConnection connection) {
        this.connection = Objects.requireNonNull(connection, "connection");
    }

    /** Register a mock host API. The handler executes inside the JUnit JVM. */
    public void register(String api, Function<Map<String, Object>, ?> handler) {
        if (api == null || api.isBlank()) throw new IllegalArgumentException("api 不能为空");
        Objects.requireNonNull(handler, "handler");
        callbackServer.start();
        handlers.put(api, handler);
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("type", "service.register");
        request.put("api", api);
        request.put("callbackHost", "127.0.0.1");
        request.put("callbackPort", callbackServer.port());
        request.put("callbackToken", callbackServer.token());
        connection.request(request);
    }

    /** Register a fixed response, useful for simple mocks. */
    public void registerResult(String api, Object result) {
        register(api, ignored -> result);
    }

    public void unregister(String api) {
        if (api == null || api.isBlank()) return;
        connection.request(Map.of("type", "service.unregister", "api", api));
        handlers.remove(api);
    }

    public void clear() {
        try {
            connection.request(Map.of("type", "service.clear"));
        } finally {
            handlers.clear();
            callbackServer.close();
        }
    }

    @Override public void close() { clear(); }

    private final class CallbackServer implements Closeable {
        private final String token = createToken();
        private final ExecutorService workers = Executors.newCachedThreadPool(r -> {
            Thread thread = new Thread(r, "quyvera-test-service-callback");
            thread.setDaemon(true);
            return thread;
        });
        private volatile ServerSocket server;
        private volatile boolean running;

        synchronized void start() {
            if (running) return;
            try {
                server = new ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"));
                running = true;
                Thread acceptor = new Thread(this::acceptLoop, "quyvera-test-service-acceptor");
                acceptor.setDaemon(true);
                acceptor.start();
            } catch (IOException e) {
                throw new PluginTestException("启动 JUnit 模拟服务回调端口失败", e);
            }
        }

        int port() { if (!running || server == null) throw new IllegalStateException("回调服务尚未启动"); return server.getLocalPort(); }
        String token() { return token; }

        private void acceptLoop() {
            while (running) {
                try {
                    Socket socket = server.accept();
                    workers.submit(() -> handle(socket));
                } catch (IOException e) {
                    if (running) throw new PluginTestException("接收 Runtime 服务回调失败", e);
                }
            }
        }

        private void handle(Socket socket) {
            try (socket;
                 BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {
                socket.setSoTimeout(30000);
                String line = reader.readLine();
                JSONObject request = line == null ? null : JSON.parseObject(line);
                if (request == null || !token.equals(request.getString("token"))) {
                    write(writer, Map.of("success", false, "message", "模拟服务回调认证失败"));
                    return;
                }
                String api = request.getString("api");
                Function<Map<String, Object>, ?> handler = handlers.get(api);
                if (handler == null) {
                    write(writer, Map.of("success", false, "message", "未注册模拟服务: " + api));
                    return;
                }
                Map<String, Object> params = request.getJSONObject("params") == null
                        ? Map.of()
                        : new LinkedHashMap<>(request.getJSONObject("params"));
                try {
                    Object result = handler.apply(params);
                    Map<String, Object> response = new LinkedHashMap<>();
                    response.put("success", true);
                    response.put("result", result);
                    write(writer, response);
                } catch (Throwable e) {
                    write(writer, Map.of("success", false, "message",
                            e.getMessage() == null ? e.getClass().getName() : e.getMessage()));
                }
            } catch (Throwable ignored) {
                // The callback socket is isolated; the Runtime reports connection failures to the test.
            }
        }

        private void write(BufferedWriter writer, Object value) throws IOException {
            writer.write(JSON.toJSONString(value));
            writer.newLine();
            writer.flush();
        }

        @Override public synchronized void close() {
            running = false;
            if (server != null) try { server.close(); } catch (IOException ignored) { }
            server = null;
            workers.shutdownNow();
        }
    }

    private static String createToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
