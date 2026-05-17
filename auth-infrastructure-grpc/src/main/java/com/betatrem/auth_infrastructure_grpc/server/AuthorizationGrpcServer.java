package com.betatrem.auth_infrastructure_grpc.server;

import com.betatrem.auth_infrastructure_grpc.services.AuthorizationGrpcService;
import io.grpc.Server;
import io.grpc.ServerInterceptor;
import io.grpc.ServerInterceptors;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;

import java.util.List;
import java.util.Map;

import org.springframework.context.SmartLifecycle;

import com.betatrem.shared_kernel_application.common.interfaces.logger.ILoggerFactory;
import com.betatrem.shared_kernel_application.common.interfaces.logger.IStructuredLogger;

/**
 * Boots a Netty-based gRPC server inside the infrastructure module.
 *
 * We keep this as infrastructure-only to preserve ADR-001/ADR-013 boundaries.
 */
public final class AuthorizationGrpcServer implements SmartLifecycle {

    private final Server server;
    private final IStructuredLogger logger;
    private volatile boolean running;

    public AuthorizationGrpcServer(
            int port,
            AuthorizationGrpcService service,
            List<ServerInterceptor> interceptors,
            ILoggerFactory loggerFactory) {
        this.server = NettyServerBuilder.forPort(port)
                .addService(ServerInterceptors.intercept(service.bindService(), interceptors))
                .build();
        this.logger = loggerFactory != null ? loggerFactory.create(AuthorizationGrpcServer.class) : null;
    }

    @Override
    public void start() {
        try {
            server.start();
            running = true;
            if (logger != null) {
                logger.info("gRPC server started", java.util.Map.of(
                        "port", server.getPort()));
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to start gRPC server", e);
        }
    }

    @Override
    public void stop() {
        try {
            server.shutdown();
        } finally {
            running = false;
        }
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }

    @Override
    public int getPhase() {
        // Start late (after most beans), stop early.
        return Integer.MAX_VALUE;
    }
}
