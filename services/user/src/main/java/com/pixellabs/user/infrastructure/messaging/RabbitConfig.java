package com.pixellabs.user.infrastructure.messaging;

import com.pixellabs.libs.eventbus.Exchanges;
import com.pixellabs.libs.eventbus.RoutingKeys;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.SimpleMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class RabbitConfig {
    @Bean
    public JacksonJsonMessageConverter jacksonJsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(
        ConnectionFactory connectionFactory,
        JacksonJsonMessageConverter jacksonJsonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jacksonJsonMessageConverter);
        return template;
    }

    @Bean(name = "rawRabbitListenerContainerFactory")
    public SimpleRabbitListenerContainerFactory rawRabbitListenerContainerFactory(
        ConnectionFactory connectionFactory) {

        SimpleRabbitListenerContainerFactory factory =
            new SimpleRabbitListenerContainerFactory();

        factory.setConnectionFactory(connectionFactory);
        factory.setDefaultRequeueRejected(false);
        factory.setMessageConverter(new SimpleMessageConverter());

        return factory;
    }
    
	// Exchanges
    @Bean
    public DirectExchange userDlx() { return new DirectExchange(Exchanges.USER_DLX); }
	@Bean
    public DirectExchange userExchange() {
        return new DirectExchange(Exchanges.USER);
    }
    @Bean
    public TopicExchange keycloakTopicExchange() { return new TopicExchange(Exchanges.KEYCLOAK, true, false); }
	
	// Queues
	@Bean
    public Queue userCreatedQueue() {
        return QueueBuilder.durable(RabbitQueues.ACCOUNT_USER_CREATED_QUEUE)
            .withArgument("x-dead-letter-exchange", Exchanges.USER_DLX)
            .withArgument("x-dead-letter-routing-key", RabbitRoutingKeys.ACCOUNT_USER_CREATED_DLQ_KEY)
            .withArgument("x-message-ttl", Duration.ofHours(24).toMillis())
            .build();
    }
    @Bean
    public Queue userCreatedDeadLetterQueue() {
        return QueueBuilder.durable(RabbitQueues.ACCOUNT_USER_CREATED_DLQ_QUEUE).build();
    }

    @Bean
    public Queue keycloakClientEventQueue() { return QueueBuilder.durable(RabbitQueues.KEYCLOAK_CLIENT_EVENTS_QUEUE).build(); }

	// Bindings
    @Bean
    public Binding userCreatedRequestBinding() {
        return BindingBuilder.bind(userCreatedQueue())
                             .to(userExchange())
                             .with(RoutingKeys.EVENT_USER_CREATED);
    }
    @Bean
    public Binding userCreatedRequestDeadLetterBinding() {
        return BindingBuilder.bind(userCreatedDeadLetterQueue())
            .to(userDlx())
            .with(RabbitRoutingKeys.ACCOUNT_USER_CREATED_DLQ_KEY);
    }

    @Bean
    public Binding keycloakClientEventBinding() {
        return BindingBuilder
            .bind(keycloakClientEventQueue())
            .to(keycloakTopicExchange())
            .with(RoutingKeys.EVENT_KEYCLOAK_CLIENT);
    }
    @Bean
    public Binding keycloakAdminEventBinding() {
        return BindingBuilder
            .bind(keycloakClientEventQueue())
            .to(keycloakTopicExchange())
            .with(RoutingKeys.EVENT_KEYCLOAK_ADMIN);
    }
}
