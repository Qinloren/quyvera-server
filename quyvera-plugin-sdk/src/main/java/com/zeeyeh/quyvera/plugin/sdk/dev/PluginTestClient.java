package com.zeeyeh.quyvera.plugin.sdk.dev;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

/** Client used by plugin JUnit tests to communicate with the running dev Runtime JVM. */
public final class PluginTestClient implements PluginTestContext {
    public static final String DEFAULT_HOST = "127.0.0.1";
    public static final int DEFAULT_PORT = 28765;
    public static final String CONFIG_PROPERTY = "quyvera.plugin.test.config";

    private final PluginTestConnection connection;
    private final PluginTestExtensionClient extensions;
    private final PluginTestEventClient events;
    private final PluginTestServiceClient services;
    private final String pluginName;

    private PluginTestClient(String host, int port, String token) {
        connection = PluginTestConnection.connect(host, port, token);
        extensions = new PluginTestExtensionClient(connection);
        events = new SocketPluginTestEventClient(host, port, token);
        services = new PluginTestServiceClient(connection);
        JSONObject status = connection.request(Map.of("type", "runtime.status"));
        if (!status.getBooleanValue("running")) {
            connection.close();
            throw new PluginTestException("Quyvera Development Runtime 中没有正在运行的插件");
        }
        pluginName = status.getString("pluginName");
    }

    public static PluginTestClient connect() {
        String explicitHost = System.getProperty("quyvera.plugin.test.host");
        String explicitPort = System.getProperty("quyvera.plugin.test.port");
        String explicitToken = System.getProperty("quyvera.plugin.test.token");
        if (explicitHost != null && explicitPort != null && explicitToken != null) {
            return connect(explicitHost, Integer.parseInt(explicitPort), explicitToken);
        }
        Path configPath = resolveConfigPath();
        if (!Files.isRegularFile(configPath)) {
//            throw new PluginTestException("找不到开发测试配置文件: " + configPath + "。请先执行 mvn quyvera:run 或 mvn quyvera:debug。");
            return null;
        }
        try {
            JSONObject config = JSON.parseObject(Files.readString(configPath));
            return connect(config.getString("host"), config.getIntValue("port"), config.getString("token"));
        } catch (PluginTestException e) {
            throw e;
        } catch (Exception e) {
            throw new PluginTestException("读取开发测试配置失败: " + configPath, e);
        }
    }

    private static Path resolveConfigPath() {
        String configured = System.getProperty(CONFIG_PROPERTY);
        if (configured != null && !configured.isBlank()) return Paths.get(configured).toAbsolutePath().normalize();
        return Paths.get("target", "quyvera", "test-runtime.json").toAbsolutePath().normalize();
    }

    public static PluginTestClient connect(String host, int port, String token) {
        if (host == null || host.isBlank() || port < 1 || port > 65535 || token == null || token.isBlank()) {
            throw new IllegalArgumentException("host、port、token 参数无效");
        }
        return new PluginTestClient(host, port, token);
    }

    @Override public PluginTestExtensionClient extensions() { return extensions; }
    @Override public PluginTestEventClient events() { return events; }
    @Override public PluginTestServiceClient services() { return services; }
    @Override public String pluginName() { return pluginName; }
    @Override public void close() {
        try { services.close(); } finally {
            try { events.clear(); } finally { connection.close(); }
        }
    }
}
