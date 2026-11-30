package com.pixellabs.libs.messaging.configs;

import com.pixellabs.libs.messaging.outbox.OutboxEventRoutingRegistry;
import com.pixellabs.libs.messaging.outbox.OutboxEventRoute;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MessagingConfig {
    @Bean
    @ConditionalOnMissingBean(OutboxEventRoutingRegistry.class)
    public OutboxEventRoutingRegistry eventRoutingRegistry() {
        return new OutboxEventRoutingRegistry() {
            @Override
            public OutboxEventRoute routeFor(String eventType) {
                throw new IllegalArgumentException(
                    "No route configured for: " + eventType
                );
            }
            @Override
            public Class<?> getEventClass(String eventType) {
                throw new IllegalArgumentException(
                    "No event class configured for: " + eventType
                );
            }
        };
    }
}
