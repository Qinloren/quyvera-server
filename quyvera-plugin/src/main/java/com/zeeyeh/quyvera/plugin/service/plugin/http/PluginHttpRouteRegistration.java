package com.zeeyeh.quyvera.plugin.service.plugin.http;

import com.zeeyeh.quyvera.plugin.sdk.http.PluginHttpRoute;
import lombok.Getter;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

/**
 * 运行时路由对象
 * @author Qinloren
 * @date 2026/11/22 15:20
 */
@Getter
public class PluginHttpRouteRegistration {

    /**
     * 插件Id
     */
    private final String pluginId;

    /**
     * 请求方法
     */
    private final String method;

    /**
     * 插件相对路径
     */
    private final String path;

    /**
     * 完整http路径
     */
    private final String fullPath;

    /**
     * spring路径匹配规则
     */
    private final PathPattern pattern;

    /**
     * 路由注册信息
     */
    private final PluginHttpRoute route;

    /**
     * 注册时间
     */
    private final long registeredAt;

    public PluginHttpRouteRegistration(String pluginId, PluginHttpRoute route, PathPatternParser parser) {
        this.pluginId = pluginId;
        this.method = route.getMethod();
        this.path = route.getPath();
        this.fullPath = buildFullPath(pluginId, route.getPath());
        this.pattern = parser.parse(fullPath);
        this.route = route;
        this.registeredAt = System.currentTimeMillis();
    }

    /**
     * 构建插件完整路径
     * @param pluginId 插件Id
     * @param pluginPath 插件路径
     * @return 完整路径
     */
    public static String buildFullPath(String pluginId, String pluginPath) {
        return "/api/plugins/" + pluginId + pluginPath;
    }
}
