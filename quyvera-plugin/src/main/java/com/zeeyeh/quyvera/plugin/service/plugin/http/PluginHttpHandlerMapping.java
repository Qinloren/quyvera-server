package com.zeeyeh.quyvera.plugin.service.plugin.http;

import com.zeeyeh.quyvera.plugin.sdk.http.PluginHttpRouteOptions;
import com.zeeyeh.quyvera.plugin.service.plugin.manager.PluginHttpRouteManager;
import jakarta.servlet.http.HttpServletRequest;
import org.jspecify.annotations.Nullable;
import org.springframework.http.server.PathContainer;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.handler.AbstractHandlerMapping;
import org.springframework.web.util.pattern.PathPattern;

/**
 * @author Qinloren
 * @date 2026/11/22 16:07
 */
@Component
public class PluginHttpHandlerMapping extends AbstractHandlerMapping {
    private final PluginHttpRouteManager routeManager;

    public PluginHttpHandlerMapping(PluginHttpRouteManager routeManager) {
        this.routeManager = routeManager;
        setOrder(-1);
        setPatternParser(routeManager.getPathPatternParser());
    }

    @Override
    protected @Nullable Object getHandlerInternal(HttpServletRequest request) throws Exception {
        String method = request.getMethod();
        String requestPath = getRequestPath(request);
        PathContainer pathContainer = PathContainer.parsePath(requestPath);
        for (PluginHttpRouteRegistration routeRegistration : routeManager.getRoutes().values()) {
            if (!routeRegistration.getMethod().equalsIgnoreCase(method)) {
                continue;
            }
            PathPattern pattern = routeRegistration.getPattern();
            PathPattern.PathMatchInfo matchInfo = pattern.matchAndExtract(pathContainer);
            if (matchInfo == null) {
                continue;
            }
            request.setAttribute(URI_TEMPLATE_VARIABLES_ATTRIBUTE, matchInfo.getUriVariables());
            request.setAttribute(PluginHttpRegistryImpl.PUBLIC_HTTP_PUBLIC_ROUTE_ATTRIBUTE, PluginHttpRouteOptions.publicRoute());
            return new PluginHttpRequestHandler(routeRegistration);
        }
        return null;
    }

    private String getRequestPath(HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && requestURI.startsWith(contextPath)) {
            requestURI = requestURI.substring(contextPath.length());
        }
        return requestURI;
    }
}
