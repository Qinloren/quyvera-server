package com.zeeyeh.quyvera.plugin.sdk.dev;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

final class SocketPluginTestEventClient implements PluginTestEventClient {
    private final String host;
    private final int port;
    private final String token;
    private final Map<String, SocketSubscription<?>> subscriptions = new ConcurrentHashMap<>();

    SocketPluginTestEventClient(String host, int port, String token) {
        this.host = host; this.port = port; this.token = token;
    }

    @Override public void publish(Object event) {
        if (event == null) throw new IllegalArgumentException("event 不能为空");
        try (PluginTestConnection connection = PluginTestConnection.connect(host, port, token)) {
            connection.request(Map.of("type", "event.publish", "eventClass", event.getClass().getName(), "event", JSON.toJSONString(event)));
        }
    }

    @Override public <T> PluginTestEventSubscription listen(Class<T> eventType, PluginTestEventListener<T> listener) {
        if (eventType == null || listener == null) throw new IllegalArgumentException("eventType 和 listener 不能为空");
        String id = UUID.randomUUID().toString();
        SocketSubscription<T> subscription = new SocketSubscription<>(id, eventType, listener);
        subscriptions.put(id, subscription);
        try {
            subscription.start();
            return subscription;
        } catch (RuntimeException exception) {
            subscriptions.remove(id);
            throw exception;
        }
    }

    @Override public void clear() {
        subscriptions.values().forEach(SocketSubscription::unsubscribe);
        subscriptions.clear();
    }

    private final class SocketSubscription<T> implements PluginTestEventSubscription {
        private final String id;
        private final Class<T> eventType;
        private final PluginTestEventListener<T> listener;
        private volatile boolean active;
        private Socket socket;
        private BufferedReader reader;
        private BufferedWriter writer;
        private Thread thread;

        private SocketSubscription(String id, Class<T> eventType, PluginTestEventListener<T> listener) {
            this.id = id; this.eventType = eventType; this.listener = listener;
        }

        private void start() {
            try {
                socket = new Socket();
                socket.connect(new InetSocketAddress(host, port), 3000);
                socket.setKeepAlive(true);
                reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
                send(Map.of("type", "event.subscribe", "subscriptionId", id, "eventClass", eventType.getName(), "token", token));
                String ack = reader.readLine();
                JSONObject response = ack == null ? null : JSON.parseObject(ack);
                if (response == null || !response.getBooleanValue("success")) throw new PluginTestException(response == null ? "事件订阅连接失败" : response.getString("message"));
                active = true;
                thread = new Thread(this::readLoop, "quyvera-test-event-" + id);
                thread.setDaemon(true);
                thread.start();
            } catch (Throwable e) {
                closeSocket();
                if (e instanceof RuntimeException runtimeException) throw runtimeException;
                throw new PluginTestException("建立事件订阅失败", e);
            }
        }

        private synchronized void send(Object request) throws IOException {
            writer.write(JSON.toJSONString(request)); writer.newLine(); writer.flush();
        }

        private void readLoop() {
            try {
                String line;
                while (active && (line = reader.readLine()) != null) {
                    JSONObject message = JSON.parseObject(line);
                    if (message == null) continue;
                    if (!message.getBooleanValue("success") && message.containsKey("success")) {
                        throw new PluginTestException(message.getString("message"));
                    }
                    if (!"event".equals(message.getString("type"))) continue;
                    T event = JSON.parseObject(JSON.toJSONString(message.get("event")), eventType);
                    listener.onEvent(event);
                }
            } catch (Throwable error) {
                if (active) System.err.println("[Quyvera Test] Event subscription ended: " + error.getMessage());
            } finally { active = false; closeSocket(); subscriptions.remove(id); }
        }

        @Override public void unsubscribe() {
            if (!active) { closeSocket(); subscriptions.remove(id); return; }
            active = false;
            try { send(Map.of("type", "event.unsubscribe", "subscriptionId", id, "token", token)); }
            catch (IOException ignored) { }
            closeSocket();
            subscriptions.remove(id);
        }
        @Override public boolean isActive() { return active; }
        private void closeSocket() { try { if (socket != null) socket.close(); } catch (IOException ignored) { } }
    }
}
