package com.yakovlev.shippingservice.kafka;

import com.yakovlev.shippingservice.dto.ShippingDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ShippingProducer {

    private final KafkaTemplate<String, ShippingDto> kafkaTemplate;

    @Value("${app.kafka.topic.sent-orders}")
    private String sentOrdersTopic;

    public void sendShipment(ShippingDto shippingDto) {
        log.info("Sending shipment confirmation to topic {}: orderId={}",
                sentOrdersTopic, shippingDto.getOrderId());

        kafkaTemplate.send(sentOrdersTopic, String.valueOf(shippingDto.getOrderId()), shippingDto)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Shipment confirmation sent successfully for order: {}, partition: {}",
                                shippingDto.getOrderId(),
                                result.getRecordMetadata().partition());
                    } else {
                        log.error("Failed to send shipment confirmation for order: {}",
                                shippingDto.getOrderId(), ex);
                    }
                });
    }
}