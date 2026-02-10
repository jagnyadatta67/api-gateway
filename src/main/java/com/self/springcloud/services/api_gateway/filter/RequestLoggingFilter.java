package com.self.springcloud.services.api_gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.cloud.client.loadbalancer.reactive.ReactiveLoadBalancer;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.HandlerFilterFunction;
import org.springframework.web.servlet.function.HandlerFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@Component
@Order(1)
public class RequestLoggingFilter implements HandlerFilterFunction<ServerResponse, ServerResponse> {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    public ServerResponse filter(ServerRequest request, HandlerFunction<ServerResponse> next) throws Exception {

        log.info("╔════════════════════════════════════════════════════════╗");
        log.info("║  STEP 1: REQUEST ARRIVED AT GATEWAY                   ║");
        log.info("╚════════════════════════════════════════════════════════╝");
        log.info("→ Method: {}", request.method());
        log.info("→ Path: {}", request.path());
        log.info("→ URI: {}", request.uri());
        log.info("→ Headers: {}", request.headers().asHttpHeaders());

        ServerResponse response = next.handle(request);

        log.info("╔════════════════════════════════════════════════════════╗");
        log.info("║  STEP 8: RESPONSE SENT BACK TO CLIENT                 ║");
        log.info("╚════════════════════════════════════════════════════════╝");
        log.info("→ Status: {}", response.statusCode());

        return response;
    }
}