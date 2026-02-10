package com.self.springcloud.services.api_gateway.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.server.mvc.common.MvcUtils;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayServerResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.HandlerFunction;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates.path;
import static org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions.lb;

@Configuration
public class GatewayConfig {

    private static final Logger log = LoggerFactory.getLogger(GatewayConfig.class);

    @Bean
    public RouterFunction<ServerResponse> orderServiceRoute() {
        log.info("========================================");
        log.info("CREATING GATEWAY ROUTE FOR ORDER SERVICE");
        log.info("========================================");

        return route("order-service")
                .route(path("/api/orders/**"), http())

                // Log before load balancing
                .before(request -> {
                    log.info("╔════════════════════════════════════════════════════════╗");
                    log.info("║  STEP 2: PATH MATCHED /api/orders/**                  ║");
                    log.info("╚════════════════════════════════════════════════════════╝");
                    log.info("→ Matched Path: {}", request.path());
                    return request;
                })

                // Load balancer filter
                .filter(lb("ORDER-SERVICE"))

                // Log after load balancing
                .after((request, response) -> {
                    log.info("╔════════════════════════════════════════════════════════╗");
                    log.info("║  STEP 7: REQUEST FORWARDED TO SELECTED INSTANCE       ║");
                    log.info("╚════════════════════════════════════════════════════════╝");

                    // Try to get the resolved URL
                    var attributes = request.attributes();
                    log.info("→ Request attributes: {}", attributes.keySet());

                    return response;
                })

                .build();
    }
}