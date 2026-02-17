package com.yakovlev.paymentservice.kafka;

import com.yakovlev.paymentservice.dto.OrderDto;
import com.yakovlev.paymentservice.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderConsumer {

    private final PaymentService paymentService;

    @KafkaListener(
            topics = "${app.kafka.topic.new-orders}",
            groupId = "${app.kafka.consumer.group-id}",
            containerFactory = "orderKafkaListenerContainerFactory"
    )
    public void consumeOrder(
            @Payload OrderDto orderDto,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment) {

        log.info("Received order from partition {} with offset {}: orderId={}",
                partition, offset, orderDto.getOrderId());

        try {
            paymentService.processPayment(orderDto);
            acknowledgment.acknowledge();
            log.info("Successfully processed payment for order: {}", orderDto.getOrderId());
        } catch (Exception e) {
            log.error("Error processing payment for order: {}", orderDto.getOrderId(), e);
        }
    }
}