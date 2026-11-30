package com.pixellabs.notification.infrastructure.messaging;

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
    public DirectExchange bookingDlx() { return new DirectExchange(Exchanges.BOOKING_DLX); }
	@Bean
    public DirectExchange bookingExchange() {
        return new DirectExchange(Exchanges.BOOKING);
    }
	
	// Queues
	@Bean
    public Queue bookingReservedQueue() {
        return QueueBuilder.durable(RabbitQueues.NOTIFICATION_BOOKING_RESERVED_QUEUE)
            .withArgument("x-dead-letter-exchange", Exchanges.BOOKING_DLX)
            .withArgument("x-dead-letter-routing-key", RabbitRoutingKeys.NOTIFICATION_BOOKING_RESERVED_DLQ_KEY)
            .withArgument("x-message-ttl", Duration.ofHours(24).toMillis())
            .build();
    }
    @Bean
    public Queue bookingReservedDeadLetterQueue() {
        return QueueBuilder.durable(RabbitQueues.NOTIFICATION_BOOKING_RESERVED_QUEUE_DLQ).build();
    }
	@Bean
    public Queue bookingCanceledQueue() {
        return QueueBuilder.durable(RabbitQueues.NOTIFICATION_BOOKING_CANCELED_QUEUE).build();
    }
	@Bean
    public Queue bookingCompletedQueue() {
        return QueueBuilder.durable(RabbitQueues.NOTIFICATION_BOOKING_COMPLETED_QUEUE).build();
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
            .with(RabbitRoutingKeys.NOTIFICATION_BOOKING_RESERVED_DLQ_KEY);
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
}
