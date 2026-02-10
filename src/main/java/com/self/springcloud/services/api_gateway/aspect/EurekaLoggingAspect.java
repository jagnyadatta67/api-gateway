package com.self.springcloud.services.api_gateway.aspect;

import com.netflix.discovery.shared.Application;
import com.netflix.discovery.shared.Applications;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class EurekaLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(EurekaLoggingAspect.class);

    @Around("execution(* com.netflix.discovery.DiscoveryClient.getInstancesById(..))")
    public Object logGetInstances(ProceedingJoinPoint joinPoint) throws Throwable {
        String serviceId = (String) joinPoint.getArgs()[0];

        log.info("╔════════════════════════════════════════════════════════╗");
        log.info("║  STEP 4: GATEWAY ASKING EUREKA FOR INSTANCES          ║");
        log.info("╚════════════════════════════════════════════════════════╝");
        log.info("→ Querying Eureka for service: {}", serviceId);

        Object result = joinPoint.proceed();

        log.info("╔════════════════════════════════════════════════════════╗");
        log.info("║  STEP 5: EUREKA RESPONDS WITH INSTANCE LIST           ║");
        log.info("╚════════════════════════════════════════════════════════╝");

        if (result instanceof java.util.List) {
            java.util.List<?> instances = (java.util.List<?>) result;
            log.info("→ Total instances found: {}", instances.size());

            int i = 1;
            for (Object instance : instances) {
                if (instance instanceof com.netflix.appinfo.InstanceInfo) {
                    com.netflix.appinfo.InstanceInfo info = (com.netflix.appinfo.InstanceInfo) instance;
                    log.info("→ Instance {}: {{ host: \"{}\", port: {}, status: \"{}\" }}",
                            i++, info.getHostName(), info.getPort(), info.getStatus());
                }
            }
        }

        return result;
    }
}