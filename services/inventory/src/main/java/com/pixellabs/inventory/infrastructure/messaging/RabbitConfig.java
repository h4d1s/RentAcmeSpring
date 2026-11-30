package com.pixellabs.inventory.infrastructure.messaging;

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
    private static final long MESSAGE_TTL =
        Duration.ofHours(24).toMillis();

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
    public DirectExchange inventoryDlx() { return new DirectExchange(Exchanges.INVENTORY_DLX); }
	@Bean
    public DirectExchange bookingExchange() {
        return new DirectExchange(Exchanges.BOOKING);
    }
	@Bean
    public DirectExchange inventoryExchange() {
        return new DirectExchange(Exchanges.INVENTORY);
    }
	
	// Queues
	@Bean
    public Queue bookingCanceledQueue() {
        return QueueBuilder.durable(RabbitQueues.INVENTORY_BOOKING_CANCELED_QUEUE).build();
    }
	@Bean
    public Queue bookingCompletedQueue() {
        return QueueBuilder.durable(RabbitQueues.INVENTORY_BOOKING_COMPLETED_QUEUE).build();
    }
    @Bean
    public Queue bookingExpiredQueue() {
        return QueueBuilder.durable(RabbitQueues.INVENTORY_BOOKING_EXPIRED_QUEUE).build();
    }
    @Bean
    public Queue bookingNoShowQueue() {
        return QueueBuilder.durable(RabbitQueues.INVENTORY_BOOKING_NO_SHOW_QUEUE).build();
    }
    @Bean
    public Queue bookingReturnedQueue() {
        return QueueBuilder.durable(RabbitQueues.INVENTORY_BOOKING_RETURNED_QUEUE).build();
    }
	
	@Bean
    public Queue vehicleLockCommandQueue() {
        return QueueBuilder.durable(RabbitQueues.INVENTORY_VEHICLE_LOCK_COMMAND_QUEUE)
            .withArgument("x-dead-letter-exchange", Exchanges.INVENTORY_DLX)
            .withArgument("x-dead-letter-routing-key", RabbitRoutingKeys.INVENTORY_VEHICLE_LOCK_COMMAND_DLQ_KEY)
            .withArgument("x-message-ttl", MESSAGE_TTL)
            .build();
    }
    @Bean
    public Queue vehicleLockCommandDeadLetterQueue() {
        return QueueBuilder.durable(RabbitQueues.INVENTORY_VEHICLE_LOCK_COMMAND_DLQ).build();
    }
	@Bean
    public Queue vehicleUnlockCommandQueue() {
        return QueueBuilder.durable(RabbitQueues.INVENTORY_VEHICLE_UNLOCK_COMMAND_QUEUE)
            .withArgument("x-dead-letter-exchange", Exchanges.INVENTORY_DLX)
            .withArgument("x-dead-letter-routing-key", RabbitRoutingKeys.INVENTORY_VEHICLE_UNLOCK_COMMAND_DLQ_KEY)
            .withArgument("x-message-ttl", MESSAGE_TTL)
            .build();
    }
    @Bean
    public Queue vehicleUnlockCommandDeadLetterQueue() {
        return QueueBuilder.durable(RabbitQueues.INVENTORY_VEHICLE_UNLOCK_COMMAND_DLQ).build();
    }
    @Bean
    public Queue vehicleUnlockQueue() {
        return QueueBuilder.durable(RabbitQueues.INVENTORY_VEHICLE_UNLOCK_QUEUE)
            .build();
    }

	// Bindings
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
    public Binding bookingExpiredBinding() {
        return BindingBuilder.bind(bookingExpiredQueue())
            .to(bookingExchange())
            .with(RoutingKeys.EVENT_BOOKING_EXPIRED);
    }
    @Bean
    public Binding bookingNoShowBinding() {
        return BindingBuilder.bind(bookingNoShowQueue())
            .to(bookingExchange())
            .with(RoutingKeys.EVENT_BOOKING_NO_SHOW);
    }
    @Bean
    public Binding bookingReturnedQueueBinding() {
        return BindingBuilder.bind(bookingReturnedQueue())
            .to(bookingExchange())
            .with(RoutingKeys.EVENT_BOOKING_RETURNED);
    }
    
    @Bean
    public Binding vehicleLockCommandBinding() {
        return BindingBuilder.bind(vehicleLockCommandQueue())
                             .to(inventoryExchange())
                             .with(RoutingKeys.COMMAND_VEHICLE_LOCK);
    }
    @Bean
    public Binding vehicleLockCommandDeadLetterBinding() {
        return BindingBuilder.bind(vehicleLockCommandDeadLetterQueue())
            .to(inventoryDlx())
            .with(RabbitRoutingKeys.INVENTORY_VEHICLE_LOCK_COMMAND_DLQ_KEY);
    }
    @Bean
    public Binding vehicleUnlockCommandBinding() {
        return BindingBuilder.bind(vehicleUnlockCommandQueue())
                             .to(inventoryExchange())
                             .with(RoutingKeys.COMMAND_VEHICLE_UNLOCK);
    }
    @Bean
    public Binding vehicleUnlockCommandDeadLetterBinding() {
        return BindingBuilder.bind(vehicleUnlockCommandDeadLetterQueue())
            .to(inventoryDlx())
            .with(RabbitRoutingKeys.INVENTORY_VEHICLE_UNLOCK_COMMAND_DLQ_KEY);
    }
    @Bean
    public Binding vehicleUnlockBinding() {
        return BindingBuilder.bind(vehicleUnlockQueue())
            .to(inventoryExchange())
            .with(RoutingKeys.EVENT_VEHICLE_UNLOCKED);
    }
}