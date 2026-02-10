package com.self.springcloud.services.api_gateway.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.loadbalancer.core.ReactorLoadBalancer;
import org.springframework.cloud.loadbalancer.core.RoundRobinLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
@LoadBalancerClient(name = "ORDER-SERVICE", configuration = LoadBalancerConfig.LoadBalancerConfiguration.class)
public class LoadBalancerConfig {

    public static class LoadBalancerConfiguration {

        private static final Logger log = LoggerFactory.getLogger(LoadBalancerConfiguration.class);

        @Bean
        public ReactorLoadBalancer<ServiceInstance> reactorServiceInstanceLoadBalancer(
                Environment environment,
                LoadBalancerClientFactory loadBalancerClientFactory) {

            String name = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);

            // Fallback if property is not set
            if (name == null || name.isEmpty()) {
                name = "ORDER-SERVICE";
            }

            final String serviceName = name;

            return new RoundRobinLoadBalancer(
                    loadBalancerClientFactory.getLazyProvider(serviceName, ServiceInstanceListSupplier.class),
                    serviceName) {

                @Override
                public reactor.core.publisher.Mono<org.springframework.cloud.client.loadbalancer.Response<ServiceInstance>> choose(
                        org.springframework.cloud.client.loadbalancer.Request request) {

                    log.info("╔════════════════════════════════════════════════════════╗");
                    log.info("║  STEP 3: LOAD BALANCER FILTER TRIGGERED               ║");
                    log.info("╚════════════════════════════════════════════════════════╝");
                    log.info("→ Service Name: {}", serviceName);

                    return super.choose(request).doOnNext(response -> {
                        if (response.hasServer()) {
                            ServiceInstance instance = response.getServer();

                            log.info("╔════════════════════════════════════════════════════════╗");
                            log.info("║  STEP 6: LOAD BALANCER PICKED AN INSTANCE             ║");
                            log.info("╚════════════════════════════════════════════════════════╝");
                            log.info("→ Selected Host: {}", instance.getHost());
                            log.info("→ Selected Port: {}", instance.getPort());
                            log.info("→ Selected URI: {}", instance.getUri());
                            log.info("→ Instance ID: {}", instance.getInstanceId());
                            log.info("→ Algorithm: Round Robin");
                        } else {
                            log.error("✗ No available instances found for: {}", serviceName);
                        }
                    });
                }
            };
        }
    }
}