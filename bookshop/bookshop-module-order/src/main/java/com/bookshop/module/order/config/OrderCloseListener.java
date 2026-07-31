package com.bookshop.module.order.config;

import com.bookshop.module.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
public class OrderCloseListener {

    private final OrderService orderService;

    /** 消费 DLX 队列中的"原延时消息到期后转过来的"订单号,做关单。 */
    @RabbitListener(queues = MqConfig.Q_NORMAL)
    public void onClose(Long orderId) {
        log.info("[OrderClose] consume orderId={}", orderId);
        try {
            orderService.closeIfPending(orderId);
        } catch (Exception e) {
            log.error("[OrderClose] failed: {}", e.getMessage(), e);
            // 业务异常时让 RabbitMQ 重投
            throw e;
        }
    }
}
