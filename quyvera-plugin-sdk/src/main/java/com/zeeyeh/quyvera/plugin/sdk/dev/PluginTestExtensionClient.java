package com.zeeyeh.quyvera.plugin.sdk.dev;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class PluginTestExtensionClient {
    private final PluginTestConnection connection;
    PluginTestExtensionClient(PluginTestConnection connection) { this.connection = connection; }

    public Object execute(String extensionId, String name, Object params) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("type", "extension.invoke");
        request.put("extensionId", extensionId);
        request.put("name", name);
        request.put("params", params == null ? null : JSON.parseObject(JSON.toJSONString(params)));
        JSONObject response = connection.request(request);
        Object result = response.get("result");
        return result;
    }

    public <T> T execute(String extensionId, String name, Object params, Class<T> resultType) {
        Objects.requireNonNull(resultType, "resultType");
        Object result = execute(extensionId, name, params);
        return result == null ? null : JSON.parseObject(JSON.toJSONString(result), resultType);
    }
}
