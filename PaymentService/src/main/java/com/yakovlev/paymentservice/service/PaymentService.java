package com.yakovlev.paymentservice.service;

import com.yakovlev.paymentservice.dto.OrderDto;
import com.yakovlev.paymentservice.dto.PaymentDto;
import com.yakovlev.paymentservice.entity.Payment;
import com.yakovlev.paymentservice.enums.OrderStatus;
import com.yakovlev.paymentservice.kafka.PaymentProducer;
import com.yakovlev.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentProducer paymentProducer;

    @Transactional
    public void processPayment(OrderDto orderDto) {
        log.info("Processing payment for order: {}", orderDto.getOrderId());

        boolean paymentSuccess = simulatePaymentProcessing();

        Payment payment = new Payment();
        payment.setOrderId(orderDto.getOrderId());
        payment.setUserId(orderDto.getUserId());
        payment.setAmount(orderDto.getPrice() * orderDto.getQuantity());
        payment.setPaymentMethod("CREDIT_CARD");

        if (paymentSuccess) {
            payment.setStatus(OrderStatus.PAYMENT_COMPLETED);
            payment.setPaymentDate(LocalDateTime.now());
            log.info("Payment successful for order: {}", orderDto.getOrderId());
        } else {
            payment.setStatus(OrderStatus.PAYMENT_FAILED);
            log.error("Payment failed for order: {}", orderDto.getOrderId());
        }

        Payment savedPayment = paymentRepository.save(payment);

        PaymentDto paymentDto = convertToDto(savedPayment);
        paymentProducer.sendPayment(paymentDto);
    }

    private boolean simulatePaymentProcessing() {
        return new Random().nextInt(100) < 90;
    }

    private PaymentDto convertToDto(Payment payment) {
        PaymentDto dto = new PaymentDto();
        dto.setOrderId(payment.getOrderId());
        dto.setUserId(payment.getUserId());
        dto.setAmount(payment.getAmount());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setStatus(payment.getStatus());
        dto.setPaymentDate(payment.getPaymentDate());
        return dto;
    }
}