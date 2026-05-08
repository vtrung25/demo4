package com.smartcinema.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionDTO {
    private Long id;
    private Long bookingId;
    private Double amount;
    private String status;
    private String paymentMethod;
    private String transactionCode;
    private LocalDateTime createdAt;
    private String failureReason;
}

