package com.zeeyeh.quyvera.plugin.service.plugin.discovery;

import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.pojo.Instance;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * @author Qinloren
 * @date 2026/11/17 17:39
 */
@Slf4j
@Component
public class PluginGrpcNacosRegistration {

    private final NacosDiscoveryProperties discoveryProperties;

    private final String serviceName;

    private final int grpcPort;

    private NamingService namingService;

    private String registeredIp;

    private String registeredGroup;

    private volatile boolean registered;

    public PluginGrpcNacosRegistration(
            NacosDiscoveryProperties discoveryProperties,
            @Value("${app.plugin.grpc.discovery.service-name:quyvera-plugin-grpc}")
            String serviceName,
            @Value("${spring.grpc.server.port}")
            int grpcPort) {

        this.discoveryProperties = discoveryProperties;
        this.serviceName = serviceName;
        this.grpcPort = grpcPort;
    }

    /**
     * 等待应用启动完成后注册。
     */
    @EventListener(ApplicationReadyEvent.class)
    public void register() {
        if (!discoveryProperties.isRegisterEnabled()) {
            log.info("Nacos 服务注册已禁用，跳过 gRPC 服务注册");
            return;
        }

        String ip = discoveryProperties.getIp();

        if (!StringUtils.hasText(ip)) {
            throw new IllegalStateException("无法获取 gRPC 服务注册 IP");
        }

        if (grpcPort <= 0 || grpcPort > 65535) {
            throw new IllegalStateException("无效的 gRPC 服务端口: " + grpcPort);
        }

        try {
            /*
             * 复用 Spring Cloud Alibaba 已解析的 Nacos 配置。
             * 包括 serverAddr、namespace、username、password 等。
             */
            Properties properties = new Properties();
            properties.putAll(discoveryProperties.getNacosProperties());

            namingService = NacosFactory.createNamingService(properties);

            Instance instance = createInstance(ip);

            String group = discoveryProperties.getGroup();

            namingService.registerInstance(
                    serviceName,
                    group,
                    instance
            );

            registeredIp = ip;
            registeredGroup = group;
            registered = true;

            log.info(
                    "gRPC 服务注册成功: service={}, address={}:{}",
                    serviceName,
                    ip,
                    grpcPort
            );

        } catch (NacosException e) {
            closeNamingService();
            throw new IllegalStateException("gRPC 服务注册到 Nacos 失败", e);
        } catch (RuntimeException e) {
            closeNamingService();
            throw e;
        }
    }

    private @NonNull Instance createInstance(String ip) {
        Instance instance = new Instance();
        instance.setIp(ip);
        instance.setPort(grpcPort);
        instance.setHealthy(true);
        instance.setEnabled(true);
        instance.setEphemeral(true);
        instance.setWeight(1.0);
        instance.setClusterName(discoveryProperties.getClusterName());

        Map<String, String> metadata = new HashMap<>(
                discoveryProperties.getMetadata()
        );
        metadata.put("protocol", "grpc");
        metadata.put("application", "quyvera-plugin");

        instance.setMetadata(metadata);
        return instance;
    }

    /**
     * 应用关闭时注销 gRPC 服务。
     */
    @jakarta.annotation.PreDestroy
    public void deregister() {
        if (!registered || namingService == null) {
            closeNamingService();
            return;
        }

        try {
            namingService.deregisterInstance(
                    serviceName,
                    registeredGroup,
                    registeredIp,
                    grpcPort
            );

            log.info(
                    "gRPC 服务注销成功: service={}, address={}:{}",
                    serviceName,
                    registeredIp,
                    grpcPort
            );

        } catch (NacosException e) {
            log.error("gRPC 服务注销失败: service={}", serviceName, e);
        } finally {
            registered = false;
            closeNamingService();
        }
    }

    private void closeNamingService() {
        if (namingService == null) {
            return;
        }

        try {
            namingService.shutDown();
        } catch (NacosException e) {
            log.warn("关闭 gRPC Nacos NamingService 失败", e);
        } finally {
            namingService = null;
        }
    }
}