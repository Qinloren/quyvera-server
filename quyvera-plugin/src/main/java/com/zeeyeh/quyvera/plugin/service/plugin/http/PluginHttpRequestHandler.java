package com.zeeyeh.quyvera.plugin.service.plugin.http;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.zeeyeh.quyvera.plugin.sdk.http.PluginHttpRequest;
import com.zeeyeh.quyvera.plugin.sdk.http.PluginHttpResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.HttpRequestHandler;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * @author Qinloren
 * @date 2026/11/22 15:50
 */
@RequiredArgsConstructor
public class PluginHttpRequestHandler implements HttpRequestHandler {
    private final PluginHttpRouteRegistration routeRegistration;

    @Override
    public void handleRequest(HttpServletRequest servletRequest, HttpServletResponse servletResponse) throws ServletException, IOException {
        try {
            PluginHttpRequest request = buildRequest(servletRequest);
            PluginHttpResponse response = routeRegistration.getRoute().getHandler().handle(request);
            writeResponse(servletResponse, response);
        } catch (Exception e) {
            writeError(servletResponse, e);
        }
    }

    private PluginHttpRequest buildRequest(HttpServletRequest request) throws IOException {
        Map<String, String> pathParameters = getPathParameters(request);
        Map<String, String> queryParameters = getQueryParameters(request);
        Map<String, String> headers = getHeaders(request);
        String body = request.getReader().lines().reduce("", (a, b) -> a + b);
        return new PluginHttpRequest(request.getMethod(), request.getRequestURI(), pathParameters, queryParameters, headers, body);
    }

    private Map<String, String> getPathParameters(HttpServletRequest request) {
        Object attributes = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        if (attributes instanceof Map<?,?> map) {
            Map<String, String> result = new LinkedHashMap<>();
            map.forEach((key, value) -> result.put(
                    String.valueOf(key),
                    String.valueOf(value)
            ));
            return result;
        }
        return Map.of();
    }

    private Map<String, String> getQueryParameters(HttpServletRequest request) {
        Map<String, String> result = new LinkedHashMap<>();
        request.getParameterMap().forEach((key, values) -> {
            if (values != null && values.length > 0) {
                result.put(key, values[0]);
            }
        });
        return result;
    }

    private Map<String, String> getHeaders(HttpServletRequest request) {
        Map<String, String> result = new LinkedHashMap<>();
        Enumeration<String> names = request.getHeaderNames();
        if (names == null) {
            return result;
        }
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            result.put(name.toLowerCase(Locale.ROOT), request.getHeader(name));
        }
        return result;
    }

    private void writeResponse(HttpServletResponse response, PluginHttpResponse pluginResponse) throws IOException {
        if (pluginResponse == null) {
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return;
        }
        response.setStatus(pluginResponse.getStatus());
        if (pluginResponse.getContentType() != null) {
            response.setContentType(pluginResponse.getContentType());
        }
        pluginResponse.getHeaders().forEach(response::setHeader);
        Object body = pluginResponse.getBody();
        if (body == null) {
            return;
        }
        if (body instanceof String string) {
            response.getWriter().write(string);
            return;
        }
        response.getWriter().write(JSON.toJSONString(body));
    }

    private void writeError(HttpServletResponse response, Exception exception) throws IOException {
        if (response.isCommitted()) {
            return;
        }
        response.reset();
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        response.setContentType("application/json;charset=UTF-8");
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", 500);
        jsonObject.put("message", "Plugin HTTP handler execution failed");
        response.getWriter().write(JSON.toJSONString(jsonObject));
    }
}
