package com.yakovlev.shippingservice.kafka;

import com.yakovlev.shippingservice.dto.PaymentDto;
import com.yakovlev.shippingservice.service.ShippingService;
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
public class PaymentConsumer {

    private final ShippingService shippingService;

    @KafkaListener(
            topics = "${app.kafka.topic.payed-orders}",
            groupId = "${app.kafka.consumer.group-id}",
            containerFactory = "paymentKafkaListenerContainerFactory"
    )
    public void consumePayment(
            @Payload PaymentDto paymentDto,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment) {

        log.info("Received payment confirmation from partition {} with offset {}: orderId={}",
                partition, offset, paymentDto.getOrderId());

        try {
            if ("PAYMENT_COMPLETED".equals(paymentDto.getStatus())) {
                shippingService.processShipment(paymentDto);
                acknowledgment.acknowledge();
                log.info("Successfully processed shipment for order: {}", paymentDto.getOrderId());
            } else {
                log.warn("Payment not completed for order: {}, status: {}",
                        paymentDto.getOrderId(), paymentDto.getStatus());
                acknowledgment.acknowledge();
            }
        } catch (Exception e) {
            log.error("Error processing shipment for order: {}", paymentDto.getOrderId(), e);
        }
    }
}