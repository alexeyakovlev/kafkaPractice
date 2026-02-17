package com.yakovlev.notificationservice.kafka;

import com.yakovlev.notificationservice.dto.ShippingDto;
import com.yakovlev.notificationservice.service.NotificationService;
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
public class ShippingConsumer {

    private final NotificationService notificationService;

    @KafkaListener(
            topics = "${app.kafka.topic.sent-orders}",
            groupId = "${app.kafka.consumer.group-id}",
            containerFactory = "shippingKafkaListenerContainerFactory"
    )
    public void consumeShipment(
            @Payload ShippingDto shippingDto,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment) {

        log.info("Received shipment confirmation from partition {} with offset {}: orderId={}",
                partition, offset, shippingDto.getOrderId());

        try {
            notificationService.sendOrderDeliveredNotification(shippingDto);
            acknowledgment.acknowledge();
            log.info("Notification sent successfully for order: {}", shippingDto.getOrderId());
        } catch (Exception e) {
            log.error("Error sending notification for order: {}", shippingDto.getOrderId(), e);
            acknowledgment.acknowledge();
        }
    }
}