package com.zeeyeh.quyvera.plugin.maven.runtime;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.zeeyeh.quyvera.plugin.sdk.exceptions.PluginServiceException;
import com.zeeyeh.quyvera.plugin.sdk.service.PluginServiceInvoker;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.lang.reflect.Type;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Routes plugin service invocations to handlers registered by the IDEA/JUnit process. */
public final class DevelopmentPluginServiceInvoker implements PluginServiceInvoker {
    private final Map<String, Endpoint> endpoints = new ConcurrentHashMap<>();

    public void register(String api, String host, int port, String token) {
        if (api == null || api.isBlank() || host == null || host.isBlank()
                || port < 1 || port > 65535 || token == null || token.isBlank()) {
            throw new IllegalArgumentException("模拟服务注册参数无效");
        }
        endpoints.put(api, new Endpoint(host, port, token));
    }

    public void unregister(String api) { if (api != null) endpoints.remove(api); }
    public void clear() { endpoints.clear(); }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T invoke(String api, Map<String, Object> params, Type returnType) {
        Endpoint endpoint = endpoints.get(api);
        if (endpoint == null) throw new PluginServiceException("开发测试模式未注册宿主服务模拟实现: " + api);
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("token", endpoint.token());
        request.put("api", api);
        request.put("params", params == null ? Map.of() : params);
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(endpoint.host(), endpoint.port()), 3000);
            socket.setSoTimeout(30000);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {
                writer.write(JSON.toJSONString(request));
                writer.newLine();
                writer.flush();
                String line = reader.readLine();
                if (line == null) throw new PluginServiceException("JUnit 模拟服务没有返回结果: " + api);
                JSONObject response = JSON.parseObject(line);
                if (response == null || !response.getBooleanValue("success")) {
                    throw new PluginServiceException(response == null ? "JUnit 模拟服务返回空响应: " + api : response.getString("message"));
                }
                Object result = response.get("result");
                if (result == null || returnType == null || returnType == Object.class) return (T) result;
                return (T) JSON.parseObject(JSON.toJSONString(result), returnType);
            }
        } catch (PluginServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new PluginServiceException("调用 JUnit 模拟宿主服务失败: " + api, e);
        }
    }

    private record Endpoint(String host, int port, String token) { }
}
