package com.zeeyeh.quyvera.auth.config;

import com.zeeyeh.quyvera.user.api.v1.UserServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;
import net.devh.boot.grpc.client.inject.GrpcClientBean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Qinloren
 * @date 2026/11/28 13:06
 */
@Configuration
@GrpcClientBean(
        clazz = UserServiceGrpc.UserServiceBlockingStub.class,
        beanName = "userServiceStub",
        client = @GrpcClient("quyvera-client")
)
public class GrpcApiConfiguration {
}
