package com.zeeyeh.quyvera.common.plugin.grpc;

import com.zeeyeh.quyvera.common.plugin.dispatcher.PluginApiDispatcher;
import com.zeeyeh.quyvera.plugin.api.v1.PluginApiRequest;
import com.zeeyeh.quyvera.plugin.api.v1.PluginApiResponse;
import com.zeeyeh.quyvera.plugin.api.v1.PluginApiServiceGrpc;
import io.grpc.Status;
import lombok.extern.slf4j.Slf4j;
import org.springframework.grpc.server.service.GrpcService;

import io.grpc.stub.StreamObserver;

/**
 * @author Qinloren
 * @date 2026/11/16 22:11
 */
@Slf4j
@GrpcService
public class PluginApiGrpcService
        extends PluginApiServiceGrpc.PluginApiServiceImplBase {

    private final PluginApiDispatcher dispatcher;

    public PluginApiGrpcService(PluginApiDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    @Override
    public void invoke(
            PluginApiRequest request,
            StreamObserver<PluginApiResponse> responseObserver
    ) {
        try {
            PluginApiResponse response = dispatcher.invoke(
                    request.getPluginId(),
                    request.getApi(),
                    request.getParamsJson()
            );

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception exception) {

            log.error(
                    "PluginApi 调用异常，pluginId={}, api={}",
                    request.getPluginId(),
                    request.getApi(),
                    exception
            );

            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription(
                                    "PluginApi 执行失败："
                                            + exception.getMessage()
                            )
                            .withCause(exception)
                            .asRuntimeException()
            );
        }
    }
}