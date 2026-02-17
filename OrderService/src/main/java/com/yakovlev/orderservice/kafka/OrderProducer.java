package com.yakovlev.orderservice.kafka;

import com.yakovlev.orderservice.dto.OrderDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderProducer {

    private final KafkaTemplate<String, OrderDto> kafkaTemplate;

    @Value("${app.kafka.topic.new-orders}")
    private String newOrdersTopic;

    public void sendOrder(OrderDto orderDto) {
        log.info("Sending order to topic {}: {}", newOrdersTopic, orderDto.getOrderId());

        CompletableFuture<SendResult<String, OrderDto>> future =
                kafkaTemplate.send(newOrdersTopic, String.valueOf(orderDto.getOrderId()), orderDto);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Order sent successfully: {}, partition: {}, offset: {}",
                        orderDto.getOrderId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("Failed to send order: {}", orderDto.getOrderId(), ex);
            }
        });
    }
}