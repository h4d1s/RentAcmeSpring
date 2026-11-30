package com.pixellabs.payment.infrastructure.messaging;

import com.pixellabs.libs.eventbus.Exchanges;
import com.pixellabs.libs.eventbus.RoutingKeys;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.SimpleMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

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
    public DirectExchange paymentDlx() { return new DirectExchange(Exchanges.PAYMENT_DLX); }
	@Bean
    public DirectExchange paymentExchange() {
        return new DirectExchange(Exchanges.PAYMENT);
    }
	@Bean
    public DirectExchange userExchange() {
        return new DirectExchange(Exchanges.USER);
    }
	
	// Queues
    @Bean
    public Queue paymentCreateIntentCommandQueue() {
        return QueueBuilder.durable(RabbitQueues.PAYMENT_SVC_PAYMENT_CREATE_INTENT_COMMAND_QUEUE)
            .withArgument("x-dead-letter-exchange", Exchanges.PAYMENT_DLX)
            .withArgument("x-dead-letter-routing-key", RabbitRoutingKeys.PAYMENT_SVC_PAYMENT_CREATE_INTENT_COMMAND_DLQ_KEY)
            .withArgument("x-message-ttl", Duration.ofHours(24).toMillis())
            .build();
    }
    @Bean
    public Queue paymentCreateIntentCommandDeadLetterQueue() {
        return QueueBuilder.durable(RabbitQueues.PAYMENT_SVC_PAYMENT_CREATE_INTENT_COMMAND_DLQ)
            .build();
    }
    @Bean
    public Queue paymentIntentCreatedQueue() {
        return QueueBuilder.durable(RabbitQueues.PAYMENT_SVC_PAYMENT_INTENT_CREATED_QUEUE)
            .build();
    }
	@Bean
    public Queue paymentIntentSucceededQueue() {
        return QueueBuilder.durable(RabbitQueues.PAYMENT_SVC_PAYMENT_INTENT_SUCCEEDED_QUEUE)
            .withArgument("x-dead-letter-exchange", Exchanges.PAYMENT_DLX)
            .withArgument("x-dead-letter-routing-key", RabbitRoutingKeys.PAYMENT_SVC_PAYMENT_INTENT_SUCCEEDED_DLQ_KEY)
            .withArgument("x-message-ttl", Duration.ofHours(24).toMillis())
            .build();
    }
    @Bean
    public Queue paymentIntentSucceededDeadLetterQueue() {
        return QueueBuilder.durable(RabbitQueues.PAYMENT_SVC_PAYMENT_INTENT_SUCCEEDED_DLQ)
            .build();
    }
	@Bean
    public Queue paymentIntentFailedQueue() {
        return QueueBuilder.durable(RabbitQueues.PAYMENT_SVC_PAYMENT_INTENT_FAILED_QUEUE)
            .withArgument("x-dead-letter-exchange", Exchanges.PAYMENT_DLX)
            .withArgument("x-dead-letter-routing-key", RabbitRoutingKeys.PAYMENT_SVC_PAYMENT_INTENT_FAILED_DLQ_KEY)
            .withArgument("x-message-ttl", Duration.ofHours(24).toMillis())
            .build();
    }
    @Bean
    public Queue paymentIntentFailedDeadLetterQueue() {
        return QueueBuilder.durable(RabbitQueues.PAYMENT_SVC_PAYMENT_INTENT_FAILED_DLQ)
            .build();
    }

	@Bean
    public Queue userCreatedQueue() {
        return QueueBuilder.durable(RabbitQueues.PAYMENT_SVC_USER_CREATED_QUEUE).build();
    }
	
	// Bindings
    @Bean
    public Binding paymentCreateIntentCommandBinding() {
        return BindingBuilder.bind(paymentCreateIntentCommandQueue())
            .to(paymentExchange())
            .with(RoutingKeys.COMMAND_PAYMENT_INTENT_CREATE);
    }
    @Bean
    public Binding paymentCreateIntentCommandDeadLetterBinding() {
        return BindingBuilder.bind(paymentCreateIntentCommandDeadLetterQueue())
            .to(paymentDlx())
            .with(RabbitRoutingKeys.PAYMENT_SVC_PAYMENT_CREATE_INTENT_COMMAND_DLQ_KEY);
    }
    @Bean
    public Binding paymentIntentCreatedBinding() {
        return BindingBuilder.bind(paymentIntentCreatedQueue())
            .to(paymentExchange())
            .with(RoutingKeys.EVENT_PAYMENT_INTENT_CREATED);
    }
    @Bean
    public Binding paymentIntentSucceededBinding() {
        return BindingBuilder.bind(paymentIntentSucceededQueue())
            .to(paymentExchange())
            .with(RoutingKeys.EVENT_PAYMENT_INTENT_SUCCEEDED);
    }
    @Bean
    public Binding paymentIntentSucceededDeadLetterBinding() {
        return BindingBuilder.bind(paymentIntentSucceededDeadLetterQueue())
            .to(paymentDlx())
            .with(RabbitRoutingKeys.PAYMENT_SVC_PAYMENT_INTENT_SUCCEEDED_DLQ_KEY);
    }
    @Bean
    public Binding paymentIntentFailedBinding() {
        return BindingBuilder.bind(paymentIntentFailedQueue())
            .to(paymentExchange())
            .with(RoutingKeys.EVENT_PAYMENT_INTENT_FAILED);
    }
    @Bean
    public Binding paymentIntentFailedDeadLetterBinding() {
        return BindingBuilder.bind(paymentIntentFailedDeadLetterQueue())
            .to(paymentDlx())
            .with(RabbitRoutingKeys.PAYMENT_SVC_PAYMENT_INTENT_FAILED_DLQ_KEY);
    }

    @Bean
    public Binding userCreatedBinding() {
        return BindingBuilder.bind(userCreatedQueue())
        	.to(userExchange())
        	.with(RoutingKeys.EVENT_USER_CREATED);
    }
}
