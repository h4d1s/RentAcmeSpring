package com.pixellabs.reservation.infrastructure.messaging;

import com.pixellabs.libs.eventbus.Exchanges;
import com.pixellabs.libs.eventbus.RoutingKeys;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.DefaultJacksonJavaTypeMapper;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.SimpleMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class RabbitConfig {
    private static final long MESSAGE_TTL_24_HOURS =
        Duration.ofHours(24).toMillis();

    @Bean
    public JacksonJsonMessageConverter jacksonJsonMessageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        DefaultJacksonJavaTypeMapper typeMapper = new DefaultJacksonJavaTypeMapper();
        typeMapper.setTrustedPackages(
            "com.pixellabs.libs.eventbus.events"
        );
        converter.setJavaTypeMapper(typeMapper);
        return converter;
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
    public DirectExchange bookingDlx() { return new DirectExchange(Exchanges.BOOKING_DLX); }
    @Bean
    public DirectExchange paymentDlx() { return new DirectExchange(Exchanges.PAYMENT_DLX); }
	@Bean
    public DirectExchange bookingExchange() {
        return new DirectExchange(Exchanges.BOOKING);
    }
	@Bean
    public DirectExchange inventoryExchange() {
        return new DirectExchange(Exchanges.INVENTORY);
    }
    @Bean
    public DirectExchange paymentExchange() {
        return new DirectExchange(Exchanges.PAYMENT);
    }
	
	// Queues
	@Bean
    public Queue bookingReservedQueue() {
        return QueueBuilder.durable(RabbitQueues.RESERVATION_BOOKING_RESERVED_QUEUE)
            .withArgument("x-dead-letter-exchange", Exchanges.BOOKING_DLX)
            .withArgument("x-dead-letter-routing-key", RabbitRoutingKeys.RESERVATION_BOOKING_RESERVED_DLQ_KEY)
            .withArgument("x-message-ttl", MESSAGE_TTL_24_HOURS)
            .build();
    }
    @Bean
    public Queue bookingReservedDeadLetterQueue() {
        return QueueBuilder.durable(RabbitQueues.RESERVATION_BOOKING_RESERVED_DLQ).build();
    }
	@Bean
    public Queue bookingCanceledQueue() {
        return QueueBuilder.durable(RabbitQueues.RESERVATION_BOOKING_CANCELED_QUEUE).build();
    }
	@Bean
    public Queue bookingCompletedQueue() {
        return QueueBuilder.durable(RabbitQueues.RESERVATION_BOOKING_COMPLETED_QUEUE).build();
    }
    @Bean
    public Queue bookingFailedQueue() {
        return QueueBuilder.durable(RabbitQueues.RESERVATION_BOOKING_FAILED_QUEUE).build();
    }
    @Bean
    public Queue bookingConfirmCommandQueue() {
        return QueueBuilder.durable(RabbitQueues.RESERVATION_BOOKING_CONFIRM_COMMAND_QUEUE).build();
    }
    @Bean
    public Queue bookingReturnedQueue() {
        return QueueBuilder.durable(RabbitQueues.RESERVATION_BOOKING_RETURNED_QUEUE).build();
    }

    @Bean
    public Queue paymentIntentCreateCommandQueue() {
        return QueueBuilder.durable(RabbitQueues.RESERVATION_PAYMENT_CREATE_INTENT_COMMAND_QUEUE)
            .withArgument("x-dead-letter-exchange", Exchanges.PAYMENT_DLX)
            .withArgument("x-dead-letter-routing-key", RabbitRoutingKeys.RESERVATION_PAYMENT_INTENT_CREATE_COMMAND_DLQ_KEY)
            .withArgument("x-message-ttl", MESSAGE_TTL_24_HOURS)
            .build();
    }
    @Bean
    public Queue paymentIntentCreateDeadLetterQueue() {
        return QueueBuilder.durable(RabbitQueues.RESERVATION_PAYMENT_CREATE_INTENT_COMMAND_DLQ).build();
    }
    @Bean
    public Queue paymentIntentSucceededQueue() {
        return QueueBuilder.durable(RabbitQueues.RESERVATION_PAYMENT_INTENT_SUCCEEDED_QUEUE)
            .withArgument("x-dead-letter-exchange", Exchanges.PAYMENT_DLX)
            .withArgument("x-dead-letter-routing-key", RabbitRoutingKeys.RESERVATION_PAYMENT_INTENT_SUCCEEDED_DLQ_KEY)
            .withArgument("x-message-ttl", MESSAGE_TTL_24_HOURS)
            .build();
    }
    @Bean
    public Queue paymentIntentSucceededDeadLetterQueue() {
        return QueueBuilder.durable(RabbitQueues.RESERVATION_PAYMENT_INTENT_SUCCEEDED_DLQ).build();
    }
    @Bean
    public Queue paymentIntentFailedQueue() {
        return QueueBuilder.durable(RabbitQueues.RESERVATION_PAYMENT_INTENT_FAILED_QUEUE)
            .withArgument("x-dead-letter-exchange", Exchanges.PAYMENT_DLX)
            .withArgument("x-dead-letter-routing-key", RabbitRoutingKeys.RESERVATION_PAYMENT_INTENT_FAILED_DLQ_KEY)
            .withArgument("x-message-ttl", MESSAGE_TTL_24_HOURS)
            .build();
    }
    @Bean
    public Queue paymentIntentFailedDeadLetterQueue() {
        return QueueBuilder.durable(RabbitQueues.RESERVATION_PAYMENT_INTENT_FAILED_DLQ).build();
    }

    // Bindings
    @Bean
    public Binding bookingReservedBinding() {
        return BindingBuilder.bind(bookingReservedQueue())
            .to(bookingExchange())
            .with(RoutingKeys.EVENT_BOOKING_RESERVED);
    }
    @Bean
    public Binding bookingReservedDeadLetterBinding() {
        return BindingBuilder.bind(bookingReservedDeadLetterQueue())
            .to(bookingDlx())
            .with(RabbitRoutingKeys.RESERVATION_BOOKING_RESERVED_DLQ_KEY);
    }
    @Bean
    public Binding bookingCanceledBinding() {
        return BindingBuilder.bind(bookingCanceledQueue())
            .to(bookingExchange())
            .with(RoutingKeys.EVENT_BOOKING_CANCELED);
    }
    @Bean
    public Binding bookingCompletedBinding() {
        return BindingBuilder.bind(bookingCompletedQueue())
            .to(bookingExchange())
            .with(RoutingKeys.EVENT_BOOKING_COMPLETED);
    }
    @Bean
    public Binding bookingFailedBinding() {
        return BindingBuilder.bind(bookingFailedQueue())
            .to(bookingExchange())
            .with(RoutingKeys.EVENT_BOOKING_FAILED);
    }
    @Bean
    public Binding bookingConfirmCommandBinding() {
        return BindingBuilder.bind(bookingConfirmCommandQueue())
            .to(bookingExchange())
            .with(RoutingKeys.COMMAND_BOOKING_CONFIRM);
    }
    @Bean
    public Binding bookingReturnedQueueBinding() {
        return BindingBuilder.bind(bookingReturnedQueue())
            .to(bookingExchange())
            .with(RoutingKeys.EVENT_BOOKING_RETURNED);
    }

    @Bean
    public Binding paymentIntentCreateCommandBinding() {
        return BindingBuilder.bind(paymentIntentCreateCommandQueue())
            .to(paymentExchange())
            .with(RoutingKeys.COMMAND_PAYMENT_INTENT_CREATE);
    }
    @Bean
    public Binding paymentIntentCreateCommandDeadLetterBinding() {
        return BindingBuilder.bind(paymentIntentCreateDeadLetterQueue())
            .to(paymentDlx())
            .with(RabbitRoutingKeys.RESERVATION_PAYMENT_INTENT_CREATE_COMMAND_DLQ_KEY);
    }
    @Bean
    public Binding paymentIntentSucceededBinding() {
        return BindingBuilder.bind(paymentIntentSucceededQueue())
            .to(paymentExchange())
            .with(RoutingKeys.EVENT_PAYMENT_INTENT_SUCCEEDED);
    }
    @Bean
    public Binding paymentIntentSucceededDeadLetterBinding() {
        return BindingBuilder.bind(paymentIntentCreateDeadLetterQueue())
            .to(paymentDlx())
            .with(RabbitRoutingKeys.RESERVATION_PAYMENT_INTENT_SUCCEEDED_DLQ_KEY);
    }
    @Bean
    public Binding paymentIntentFailedBinding() {
        return BindingBuilder.bind(paymentIntentFailedQueue())
            .to(paymentExchange())
            .with(RoutingKeys.EVENT_PAYMENT_INTENT_FAILED);
    }
    @Bean
    public Binding paymentIntentFailedDeadLetterBinding() {
        return BindingBuilder.bind(paymentIntentCreateDeadLetterQueue())
            .to(paymentDlx())
            .with(RabbitRoutingKeys.RESERVATION_PAYMENT_INTENT_FAILED_DLQ_KEY);
    }
}
