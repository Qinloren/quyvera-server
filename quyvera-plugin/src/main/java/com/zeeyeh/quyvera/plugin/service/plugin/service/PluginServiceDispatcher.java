package com.zeeyeh.quyvera.plugin.service.plugin.service;

import com.alibaba.fastjson2.JSON;
import com.zeeyeh.quyvera.plugin.api.v1.PluginApiRequest;
import com.zeeyeh.quyvera.plugin.api.v1.PluginApiResponse;
import com.zeeyeh.quyvera.plugin.api.v1.PluginApiServiceGrpc;
import com.zeeyeh.quyvera.plugin.sdk.exceptions.PluginServiceException;
import io.grpc.StatusRuntimeException;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author Qinloren
 * @date 2026/11/16 20:48
 */
@Component
public class PluginServiceDispatcher {

    private final DiscoveryClient discoveryClient;

    private final GrpcChannelFactory channelFactory;

    private final PluginApiRouteProperties routeProperties;

    /**
     * 服务实例轮询计数器。
     */
    private final ConcurrentMap<String, AtomicInteger> counters =
            new ConcurrentHashMap<>();

    /**
     * gRPC Stub 缓存。
     * <p>
     * key: host:port
     */
    private final ConcurrentMap<String,
            PluginApiServiceGrpc.PluginApiServiceBlockingStub> stubCache =
            new ConcurrentHashMap<>();

    public PluginServiceDispatcher(
            DiscoveryClient discoveryClient,
            GrpcChannelFactory channelFactory,
            PluginApiRouteProperties routeProperties
    ) {
        this.discoveryClient = discoveryClient;
        this.channelFactory = channelFactory;
        this.routeProperties = routeProperties;
    }

    /**
     * 调用远程业务服务的 PluginApi。
     */
    public <T> T invoke(
            String pluginId,
            String api,
            Map<String, Object> params,
            Type returnType
    ) {
        if (pluginId == null || pluginId.isBlank()) {
            throw new PluginServiceException("插件 ID 不能为空");
        }

        if (api == null || api.isBlank()) {
            throw new PluginServiceException("API 名称不能为空");
        }

        // 1. 解析 API 命名空间。
        String serviceNamespace = resolveNamespace(api);

        // 2. 根据命名空间获取 Nacos 服务名称。
        String serviceName = routeProperties.getRoutes()
                .get(serviceNamespace);

        if (serviceName == null || serviceName.isBlank()) {
            throw new PluginServiceException(
                    "未配置 PluginApi 路由：" + serviceNamespace
            );
        }

        // 3. 从 Nacos 选择服务实例。
        ServiceInstance instance = selectInstance(serviceName);

        // 4. 获取远程服务 Stub。
        PluginApiServiceGrpc.PluginApiServiceBlockingStub stub =
                getStub(instance);

        // 5. 构建请求。
        PluginApiRequest request = PluginApiRequest.newBuilder()
                .setPluginId(pluginId)
                .setApi(api)
                .setParamsJson(JSON.toJSONString(
                        params == null ? Map.of() : params
                ))
                .build();

        // 6. 发起远程调用。
        try {
            PluginApiResponse response = stub
                    .withDeadlineAfter(
                            routeProperties.getTimeoutMillis(),
                            TimeUnit.MILLISECONDS
                    )
                    .invoke(request);

            if (!response.getSuccess()) {
                throw new PluginServiceException(
                        "远程 PluginApi 调用失败："
                                + response.getErrorCode()
                                + "，"
                                + response.getErrorMessage()
                );
            }

            // 7. JSON 转换为插件可使用的 Java 对象。
            String resultJson = response.getResultJson();

            if (resultJson.isBlank()) {
                return null;
            }

            return JSON.parseObject(resultJson, returnType);

        } catch (PluginServiceException exception) {
            throw exception;
        } catch (StatusRuntimeException exception) {
            throw new PluginServiceException(
                    "远程 PluginApi 调用异常："
                            + serviceName
                            + " / "
                            + api
                            + "，"
                            + exception.getStatus().getDescription(),
                    exception
            );
        } catch (Exception exception) {
            throw new PluginServiceException(
                    "远程 PluginApi 调用失败：" + api,
                    exception
            );
        }
    }

    /**
     * 从 API 名称提取命名空间。
     * <p>
     * user.getUserById -> user
     */
    private String resolveNamespace(String api) {
        int index = api.indexOf('.');

        if (index <= 0 || index == api.length() - 1) {
            throw new PluginServiceException(
                    "API 名称格式错误，应为 namespace.method："
                            + api
            );
        }

        return api.substring(0, index);
    }

    /**
     * 从 Nacos 选择一个有效实例。
     */
    private ServiceInstance selectInstance(String serviceName) {
        List<ServiceInstance> instances =
                discoveryClient.getInstances(serviceName);

        if (instances.isEmpty()) {
            throw new PluginServiceException(
                    "未发现可用的服务实例：" + serviceName
            );
        }

        List<ServiceInstance> available = instances.stream()
                .filter(instance ->
                        {
                            instance.getHost();
                            return !instance.getHost().isBlank() && instance.getPort() > 0;
                        }
                )
                .toList();

        if (available.isEmpty()) {
            throw new PluginServiceException(
                    "服务没有有效的 gRPC 实例：" + serviceName
            );
        }

        AtomicInteger counter = counters.computeIfAbsent(
                serviceName,
                key -> new AtomicInteger()
        );

        int index = Math.floorMod(
                counter.getAndIncrement(),
                available.size()
        );

        return available.get(index);
    }

    /**
     * 获取或创建对应实例的 gRPC Stub。
     */
    private PluginApiServiceGrpc.PluginApiServiceBlockingStub getStub(
            ServiceInstance instance
    ) {
        Map<String, String> metadata = instance.getMetadata();
        if (metadata == null) {
            throw new PluginServiceException(
                    "服务没有有效的 gRPC 端口配置: grpc-port: null"
            );
        }
        String target = instance.getHost() + ":" + metadata.get("grpc-port");
        return stubCache.computeIfAbsent(target, key -> PluginApiServiceGrpc.newBlockingStub(
                channelFactory.createChannel(key)
        ));
    }
}