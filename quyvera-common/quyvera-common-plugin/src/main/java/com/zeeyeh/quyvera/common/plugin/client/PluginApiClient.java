package com.zeeyeh.quyvera.common.plugin.client;

import com.alibaba.fastjson2.JSON;
import com.zeeyeh.quyvera.plugin.api.v1.PluginApiRequest;
import com.zeeyeh.quyvera.plugin.api.v1.PluginApiResponse;
import com.zeeyeh.quyvera.plugin.api.v1.PluginApiServiceGrpc;
import com.zeeyeh.quyvera.plugin.sdk.exceptions.PluginServiceException;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.channelfactory.GrpcChannelFactory;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author Qinloren
 * @date 2026/11/17 10:22
 */
@Slf4j
@Component
public class PluginApiClient {

    private final DiscoveryClient discoveryClient;

    private final GrpcChannelFactory channelFactory;

    private final PluginApiClientProperties properties;

    /**
     * 服务实例轮询计数器。
     */
    private final AtomicInteger counter = new AtomicInteger();

    /**
     * gRPC Stub 缓存。
     * <p>
     * key: host:port
     */
    private final ConcurrentMap<String,
                PluginApiServiceGrpc.PluginApiServiceBlockingStub> stubCache =
            new ConcurrentHashMap<>();

    public PluginApiClient(
            DiscoveryClient discoveryClient,
            GrpcChannelFactory channelFactory,
            PluginApiClientProperties properties
    ) {
        this.discoveryClient = discoveryClient;
        this.channelFactory = channelFactory;
        this.properties = properties;
    }

    /**
     * 调用插件 API。
     *
     * @param callerId   调用方服务标识
     * @param api        API 名称
     * @param params     API 参数
     * @param returnType 返回值类型，支持 Class 和 ParameterizedType
     */
    public <T> T invoke(
            String callerId,
            String api,
            Map<String, Object> params,
            Type returnType
    ) {
        if (callerId == null || callerId.isBlank()) {
            throw new PluginServiceException("调用方服务标识不能为空");
        }

        if (api == null || api.isBlank()) {
            throw new PluginServiceException("API 名称不能为空");
        }

        Objects.requireNonNull(returnType, "returnType cannot be null");

        // 1. 根据 API 命名空间解析 Nacos 服务名0
        String serviceName = properties.resolveServiceName(api);

        // 2. 发现插件宿主实例
        ServiceInstance instance = selectInstance(api);

        log.info(
                "PluginApi gRPC 连接目标: api={}, serviceName={}, host={}, port={}",
                api,
                serviceName,
                instance.getHost(),
                instance.getPort()
        );

        // 3. 获取 gRPC Stub
        PluginApiServiceGrpc.PluginApiServiceBlockingStub stub =
                getStub(instance);

        // 4. 构建请求
        PluginApiRequest request = PluginApiRequest.newBuilder()
                .setPluginId(callerId)
                .setApi(api)
                .setParamsJson(JSON.toJSONString(
                        params == null ? Map.of() : params
                ))
                .build();
        try {

            // 5. 发起远程调用
            PluginApiResponse response = stub
                    .withDeadlineAfter(
                            properties.getTimeoutMillis(),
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

            // 6. 按照调用方声明的 Type 转换返回值
            String resultJson = response.getResultJson();

            if (resultJson.isBlank() || "null".equals(resultJson)) {
                return null;
            }

            return JSON.parseObject(resultJson, returnType);

        } catch (PluginServiceException exception) {
            throw exception;
        } catch (StatusRuntimeException exception) {
            throw new PluginServiceException(
                    "远程 PluginApi gRPC 调用异常："
                            + properties.resolveServiceName(api)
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
     * Class 类型快捷调用。
     */
    public <T> T invoke(
            String callerId,
            String api,
            Map<String, Object> params,
            Class<T> returnType
    ) {
        return invoke(callerId, api, params, (Type) returnType);
    }

    /**
     * 从 Nacos 选择一个有效服务实例。
     */
    private ServiceInstance selectInstance(String api) {
        List<ServiceInstance> instances =
                discoveryClient.getInstances(properties.resolveServiceName(api));

        if (instances.isEmpty()) {
            throw new PluginServiceException(
                    "未发现可用的插件服务实例："
                            + properties.resolveServiceName(api)
            );
        }

        List<ServiceInstance> available = instances.stream()
                .filter(instance ->
                        instance.getHost() != null && !instance.getHost().isBlank() && instance.getPort() > 0
                )
                .toList();

        if (available.isEmpty()) {
            throw new PluginServiceException(
                    "插件宿主没有有效的 gRPC 服务实例："
                            + properties.resolveServiceName(api)
            );
        }

        int index = Math.floorMod(
                counter.getAndIncrement(),
                available.size()
        );

        return available.get(index);
    }

    /**
     * 获取或创建 gRPC Stub。
     */
    private PluginApiServiceGrpc.PluginApiServiceBlockingStub getStub(
            ServiceInstance instance
    ) {
        String target = instance.getHost() + ":" + instance.getPort();

        return stubCache.computeIfAbsent(target, key ->
                PluginApiServiceGrpc.newBlockingStub(
                        channelFactory.createChannel(key)
                )
        );
    }
}