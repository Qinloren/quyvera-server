package com.zeeyeh.quyvera.common.plugin.dispatcher;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.zeeyeh.quyvera.common.plugin.api.PluginApiDefinition;
import com.zeeyeh.quyvera.common.plugin.api.PluginApiRegistry;
import com.zeeyeh.quyvera.plugin.api.v1.PluginApiResponse;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * @author Qinloren
 * @date 2026/11/16 22:11
 */
@Slf4j
@Component
public class PluginApiDispatcher {

    private final PluginApiRegistry registry;

    public PluginApiDispatcher(PluginApiRegistry registry) {
        this.registry = registry;
    }

    /**
     * 执行插件 API
     */
    public PluginApiResponse invoke(
            String pluginId,
            String api,
            String paramsJson
    ) {
        try {
            if (api == null || api.isBlank()) {
                throw new ApiException(
                        "INVALID_API",
                        "API 名称不能为空"
                );
            }

            JSONObject params;

            if (paramsJson == null || paramsJson.isBlank()) {
                params = new JSONObject();
            } else {
                params = JSON.parseObject(paramsJson);

                if (params == null) {
                    params = new JSONObject();
                }
            }

            PluginApiDefinition definition = registry.get(api);

            if (definition == null) {
                throw new ApiException(
                        "API_NOT_FOUND",
                        "不存在的 PluginApi：" + api
                );
            }

            Object[] arguments = convertArguments(
                    definition,
                    params
            );

            Object result;

            try {
                result = definition.getMethod().invoke(
                        definition.getBean(),
                        arguments
                );

            } catch (InvocationTargetException exception) {

                Throwable cause = exception.getTargetException();

                // 记录插件 API 内部完整异常堆栈
                log.error(
                        "插件 API 执行异常，pluginId={}, api={}, exceptionType={}, message={}",
                        pluginId,
                        api,
                        cause.getClass().getName(),
                        cause.getMessage(),
                        cause
                );

                throw new ApiException(
                        "INVOCATION_FAILED",
                        getErrorMessage(cause)
                );
            }

            String resultJson = JSON.toJSONString(result);

            return PluginApiResponse.newBuilder()
                    .setSuccess(true)
                    .setResultJson(
                            resultJson == null ? "null" : resultJson
                    )
                    .build();

        } catch (ApiException exception) {

            return failure(
                    exception.getCode(),
                    exception.getMessage()
            );

        } catch (Exception exception) {

            // API 分发、参数解析、序列化等意外异常
            log.error(
                    "PluginApi 分发异常，pluginId={}, api={}",
                    pluginId,
                    api,
                    exception
            );

            return failure(
                    "INTERNAL_ERROR",
                    getErrorMessage(exception)
            );
        }
    }

    /**
     * 将 Map 参数转换为目标方法参数
     */
    private Object[] convertArguments(
            PluginApiDefinition definition,
            JSONObject params
    ) {
        String[] names = definition.getParameterNames();
        Type[] types = definition.getGenericParameterTypes();

        Set<String> expectedNames = new HashSet<>(
                Arrays.asList(names)
        );

        // 检查多余参数
        for (String key : params.keySet()) {
            if (!expectedNames.contains(key)) {
                throw new ApiException(
                        "INVALID_PARAMS",
                        "未知参数：" + key
                );
            }
        }

        Object[] arguments = new Object[names.length];

        for (int i = 0; i < names.length; i++) {

            String name = names[i];

            if (!params.containsKey(name)) {
                throw new ApiException(
                        "INVALID_PARAMS",
                        "缺少参数：" + name
                );
            }

            Object value = params.get(name);

            arguments[i] = convertValue(
                    value,
                    types[i],
                    name
            );
        }

        return arguments;
    }

    /**
     * 转换单个参数
     */
    private Object convertValue(
            Object value,
            Type targetType,
            String parameterName
    ) {
        if (value == null) {
            if (targetType instanceof Class<?> targetClass
                    && targetClass.isPrimitive()) {
                throw new ApiException(
                        "INVALID_PARAMS",
                        "基本类型参数不能为 null：" + parameterName
                );
            }

            return null;
        }

        try {
            String json = JSON.toJSONString(value);

            return JSON.parseObject(
                    json,
                    targetType
            );

        } catch (Exception exception) {

            log.warn(
                    "PluginApi 参数转换失败，parameter={}, targetType={}",
                    parameterName,
                    targetType.getTypeName(),
                    exception
            );

            throw new ApiException(
                    "INVALID_PARAMS",
                    "参数转换失败：" + parameterName
            );
        }
    }

    /**
     * 构建失败响应
     */
    private PluginApiResponse failure(
            String code,
            String message
    ) {
        return PluginApiResponse.newBuilder()
                .setSuccess(false)
                .setErrorCode(code)
                .setErrorMessage(
                        message == null ? "未知错误" : message
                )
                .build();
    }

    /**
     * 获取异常消息
     */
    private String getErrorMessage(Throwable throwable) {
        if (throwable == null) {
            return "未知错误";
        }

        String message = throwable.getMessage();

        if (message == null || message.isBlank()) {
            return throwable.getClass().getSimpleName();
        }

        return message;
    }

    /**
     * API 执行异常
     */
    @Getter
    private static class ApiException extends RuntimeException {

        private final String code;

        public ApiException(
                String code,
                String message
        ) {
            super(message);
            this.code = code;
        }
    }
}