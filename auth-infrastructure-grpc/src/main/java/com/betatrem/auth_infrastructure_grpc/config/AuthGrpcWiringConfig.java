package com.betatrem.auth_infrastructure_grpc.config;

import java.util.List;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.grpc.ServerInterceptor;
import com.betatrem.auth_infrastructure_grpc.server.AuthorizationGrpcErrorMapper;
import com.betatrem.auth_infrastructure_grpc.server.AuthorizationGrpcServer;
import com.betatrem.auth_infrastructure_grpc.services.AuthorizationGrpcService;
import com.betatrem.shared_kernel_application.common.interfaces.bus.IQueryBus;
import com.betatrem.shared_kernel_application.common.interfaces.logger.ILoggerFactory;
import com.betatrem.shared_services_infrastructure_starter.properties.PlatformGrpcProperties;

/**
 * gRPC server wiring for Auth service.
 *
 * Rules:
 * - Wiring lives in the bootstrap infrastructure module (centralized config).
 * - No @Value on parameters; all config is read from platform properties.
 */
@Configuration
public class AuthGrpcWiringConfig {

    @Bean
    public AuthorizationGrpcErrorMapper authorizationGrpcErrorMapper() {
        return new AuthorizationGrpcErrorMapper();
    }

    @Bean
    public AuthorizationGrpcService authorizationGrpcService(IQueryBus queryBus, AuthorizationGrpcErrorMapper errorMapper) {
        return new AuthorizationGrpcService(queryBus, errorMapper);
    }

    @Bean
    @ConditionalOnProperty(prefix = "platform.grpc.server", name = "enabled", havingValue = "true", matchIfMissing = true)
    public AuthorizationGrpcServer authorizationGrpcServer(
            PlatformGrpcProperties grpcProps,
            AuthorizationGrpcService service,
            List<ServerInterceptor> interceptors,
            Optional<ILoggerFactory> loggerFactory) {
        int port = grpcProps.getServer().getPort(); // validated as required
        return new AuthorizationGrpcServer(
                port,
                service,
                interceptors,
                loggerFactory.orElse(null));
    }
}
