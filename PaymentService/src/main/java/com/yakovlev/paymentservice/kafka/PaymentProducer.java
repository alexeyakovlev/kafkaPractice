package com.yakovlev.paymentservice.kafka;

import com.yakovlev.paymentservice.dto.PaymentDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentProducer {

    private final KafkaTemplate<String, PaymentDto> kafkaTemplate;

    @Value("${app.kafka.topic.payed-orders}")
    private String payedOrdersTopic;

    public void sendPayment(PaymentDto paymentDto) {
        log.info("Sending payment confirmation to topic {}: orderId={}",
                payedOrdersTopic, paymentDto.getOrderId());

        kafkaTemplate.send(payedOrdersTopic, String.valueOf(paymentDto.getOrderId()), paymentDto)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Payment confirmation sent successfully for order: {}, partition: {}",
                                paymentDto.getOrderId(),
                                result.getRecordMetadata().partition());
                    } else {
                        log.error("Failed to send payment confirmation for order: {}",
                                paymentDto.getOrderId(), ex);
                    }
                });
    }
}