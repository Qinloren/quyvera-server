package com.zeeyeh.quyvera.common.factory;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Function;

/**
 * @author Qinloren
 * @date 2026/11/28 13:29
 */
@Component
@RequiredArgsConstructor
public class GrpcClientFactory {
    private final DiscoveryClient discoveryClient;

    private final ConcurrentMap<String, ManagedChannel> channels = new ConcurrentHashMap<>();

    public <T> T createBlockingStub(
            String serviceName,
            Function<io.grpc.Channel, T> stubFactory) {

        ManagedChannel channel = channels.computeIfAbsent(
                serviceName,
                this::createChannel
        );

        return stubFactory.apply(channel);
    }

    private ManagedChannel createChannel(String serviceName) {
        List<ServiceInstance> instances =
                discoveryClient.getInstances(serviceName);

        if (instances.isEmpty()) {
            throw new IllegalStateException(
                    "Nacos 中未发现服务：" + serviceName
            );
        }

        ServiceInstance instance = instances.getFirst();

        String grpcPort = Objects.requireNonNull(instance.getMetadata()).get("grpc-port");

        int port = grpcPort == null
                ? instance.getPort()
                : Integer.parseInt(grpcPort);

        return ManagedChannelBuilder
                .forAddress(instance.getHost(), port)
                .usePlaintext()
                .build();
    }
}
