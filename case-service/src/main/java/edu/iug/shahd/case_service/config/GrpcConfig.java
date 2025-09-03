package edu.iug.shahd.case_service.config;

import io.grpc.health.v1.HealthCheckResponse;
import io.grpc.protobuf.services.HealthStatusManager;
import io.grpc.protobuf.services.ProtoReflectionService;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.serverfactory.GrpcServerConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class GrpcConfig {

    /**
     * Configure gRPC server with health checks and reflection
     */
    @Bean
    public GrpcServerConfigurer grpcServerConfigurer() {
        return serverBuilder -> {
            // Add health check service
            HealthStatusManager healthStatusManager = new HealthStatusManager();
            serverBuilder.addService(healthStatusManager.getHealthService());
            
            // Set service as healthy
            healthStatusManager.setStatus("", HealthCheckResponse.ServingStatus.SERVING);
            healthStatusManager.setStatus("CaseService", HealthCheckResponse.ServingStatus.SERVING);
            
            // Add reflection service for easier testing with grpcurl
            serverBuilder.addService(ProtoReflectionService.newInstance());
            
            log.info("gRPC server configured with Health Check and Reflection services");
        };
    }
}
