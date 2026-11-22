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
import java.util.LinkedHashMap;
import java.util.Map;

public final class PluginTestConnection implements AutoCloseable {
    private final Socket socket;
    private final BufferedReader reader;
    private final BufferedWriter writer;
    private final String token;

    private PluginTestConnection(String host, int port, String token) throws IOException {
        this.token = token;
        this.socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), 3000);
        socket.setSoTimeout(30000);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
    }

    public static PluginTestConnection connect(String host, int port, String token) {
        try { return new PluginTestConnection(host, port, token); }
        catch (IOException e) { throw new PluginTestException("无法连接 Quyvera Development Runtime: " + host + ":" + port, e); }
    }

    public synchronized JSONObject request(Map<String, ?> payload) {
        try {
            Map<String, Object> request = new LinkedHashMap<>();
            request.putAll(payload);
            request.put("token", token);
            writer.write(JSON.toJSONString(request));
            writer.newLine();
            writer.flush();
            String line = reader.readLine();
            if (line == null) throw new PluginTestException("Development Runtime 已关闭测试连接");
            JSONObject response = JSON.parseObject(line);
            if (response == null || !response.getBooleanValue("success")) {
                throw new PluginTestException(response == null ? "Runtime 返回空响应" : response.getString("message"));
            }
            return response;
        } catch (IOException e) { throw new PluginTestException("调用 Development Runtime 测试接口失败", e); }
    }

    public String token() { return token; }
    @Override public void close() { try { socket.close(); } catch (IOException ignored) { } }
}
