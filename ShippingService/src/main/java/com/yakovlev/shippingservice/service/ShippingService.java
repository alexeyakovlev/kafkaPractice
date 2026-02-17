package com.yakovlev.shippingservice.service;

import com.yakovlev.shippingservice.dto.PaymentDto;
import com.yakovlev.shippingservice.dto.ShippingDto;
import com.yakovlev.shippingservice.entity.Shipment;
import com.yakovlev.shippingservice.kafka.ShippingProducer;
import com.yakovlev.shippingservice.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShippingService {

    private final ShipmentRepository shipmentRepository;
    private final ShippingProducer shippingProducer;

    @Transactional
    public void processShipment(PaymentDto paymentDto) {
        log.info("Processing shipment for order: {}", paymentDto.getOrderId());

        simulateShippingProcess();

        Shipment shipment = new Shipment();
        shipment.setOrderId(paymentDto.getOrderId());
        shipment.setUserId(paymentDto.getUserId());
        shipment.setAddress("Sample Address, City, Country");
        shipment.setTrackingNumber(generateTrackingNumber());
        shipment.setCarrier(getRandomCarrier());
        shipment.setStatus("SHIPPED");
        shipment.setShippedDate(LocalDateTime.now());
        shipment.setEstimatedDelivery(LocalDateTime.now().plusDays(5));

        Shipment savedShipment = shipmentRepository.save(shipment);
        log.info("Shipment created with tracking number: {}", savedShipment.getTrackingNumber());

        ShippingDto shippingDto = convertToDto(savedShipment);
        shippingProducer.sendShipment(shippingDto);
    }

    private void simulateShippingProcess() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private String generateTrackingNumber() {
        return "TRK" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String getRandomCarrier() {
        String[] carriers = {"DHL", "UPS", "FedEx", "USPS"};
        return carriers[new Random().nextInt(carriers.length)];
    }

    private ShippingDto convertToDto(Shipment shipment) {
        ShippingDto dto = new ShippingDto();
        dto.setOrderId(shipment.getOrderId());
        dto.setUserId(shipment.getUserId());
        dto.setAddress(shipment.getAddress());
        dto.setTrackingNumber(shipment.getTrackingNumber());
        dto.setCarrier(shipment.getCarrier());
        dto.setShippedDate(shipment.getShippedDate());
        dto.setEstimatedDelivery(shipment.getEstimatedDelivery());
        return dto;
    }
}