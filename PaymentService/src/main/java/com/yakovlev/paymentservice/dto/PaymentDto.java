package com.yakovlev.paymentservice.dto;

import com.yakovlev.paymentservice.enums.OrderStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDto {
    private Long orderId;
    private Long userId;
    private Double amount;
    private String paymentMethod;
    private OrderStatus status;
    private LocalDateTime paymentDate;
}