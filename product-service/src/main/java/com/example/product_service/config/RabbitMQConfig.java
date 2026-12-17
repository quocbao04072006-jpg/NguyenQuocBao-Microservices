package com.example.product_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String EXCHANGE = "football.exchange";
    public static final String QUEUE = "order.created.queue";
    public static final String ROUTING_KEY = "order.created";
    public static final String CANCEL_QUEUE = "order.cancelled.queue";
    public static final String CANCEL_ROUTING_KEY = "order.cancelled";

    @Bean
    public DirectExchange orderExchange() { return new DirectExchange(EXCHANGE); }
    @Bean
    public Queue orderCreatedQueue() { return new Queue(QUEUE, true); }
    @Bean
    public Binding orderCreatedBinding(Queue orderCreatedQueue, DirectExchange orderExchange) {
        return BindingBuilder.bind(orderCreatedQueue).to(orderExchange).with(ROUTING_KEY);
    }
    @Bean
    public Queue orderCancelledQueue() { return new Queue(CANCEL_QUEUE, true); }
    @Bean
    public Binding orderCancelledBinding(Queue orderCancelledQueue, DirectExchange orderExchange) {
        return BindingBuilder.bind(orderCancelledQueue).to(orderExchange).with(CANCEL_ROUTING_KEY);
    }
    @Bean
    public Jackson2JsonMessageConverter messageConverter() { return new Jackson2JsonMessageConverter(); }
}
