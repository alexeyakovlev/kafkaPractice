package com.yakovlev.notificationservice.service;

import com.yakovlev.notificationservice.dto.ShippingDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationService {

    public void sendOrderDeliveredNotification(ShippingDto shippingDto) {
        log.info("=".repeat(80));
        log.info("SENDING NOTIFICATION TO USER {}", shippingDto.getUserId());
        log.info("Your order {} has been shipped!", shippingDto.getOrderId());
        log.info("Tracking number: {}", shippingDto.getTrackingNumber());
        log.info("Carrier: {}", shippingDto.getCarrier());
        log.info("Estimated delivery: {}", shippingDto.getEstimatedDelivery());
        log.info("=".repeat(80));

        simulateNotificationSending();
    }

    private void simulateNotificationSending() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}