package com.bookshop.module.order.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * RabbitMQ 配置:
 *  - 订单延时关单: 用 delayed-message-exchange,x-delayed-type=direct
 *  - 队列: order.delay.close 绑定到 order.close.exchange,DLX 到 order.dlx.exchange,
 *         由 OrderCloseConsumer 消费
 */
@Configuration
@ConditionalOnClass(name = "org.springframework.amqp.rabbit.core.RabbitTemplate")
@ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
public class MqConfig {

    public static final String EX_DELAY = "bookshop.order.delay.exchange";
    public static final String EX_DLX   = "bookshop.order.dlx.exchange";
    public static final String Q_DELAY  = "bookshop.order.delay.close";
    public static final String Q_NORMAL = "bookshop.order.close.q";
    public static final String RK_CLOSE = "close";

    @Bean
    public CustomExchange delayExchange() {
        Map<String, Object> args = Map.of("x-delayed-type", "direct");
        return new CustomExchange(EX_DELAY, "x-delayed-message", true, false, args);
    }

    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange(EX_DLX, true, false);
    }

    @Bean
    public Queue delayQueue() {
        return QueueBuilder.durable(Q_DELAY)
                .withArgument("x-dead-letter-exchange", EX_DLX)
                .withArgument("x-dead-letter-routing-key", RK_CLOSE)
                .build();
    }

    @Bean
    public Queue closeQueue() {
        return QueueBuilder.durable(Q_NORMAL).build();
    }

    @Bean
    public Binding delayBinding() {
        return BindingBuilder.bind(delayQueue()).to(delayExchange()).with(RK_CLOSE).noargs();
    }

    @Bean
    public Binding closeBinding() {
        return BindingBuilder.bind(closeQueue()).to(dlxExchange()).with(RK_CLOSE);
    }

    @Bean
    public Jackson2JsonMessageConverter jsonConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory cf, Jackson2JsonMessageConverter c) {
        RabbitTemplate t = new RabbitTemplate(cf);
        t.setMessageConverter(c);
        return t;
    }
}
