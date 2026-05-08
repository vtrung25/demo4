package com.smartcinema.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(nullable = false)
    private Double amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status; // PENDING, SUCCESS, FAILED

    @Column(length = 100)
    private String paymentMethod; // CREDIT_CARD, DEBIT_CARD, CASH, etc.

    @Column(length = 100)
    private String transactionCode; // Mã giao dịch

    @Column(columnDefinition = "TEXT")
    private String responseData; // Dữ liệu phản hồi từ gateway

    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime completedAt;

    private String failureReason; // Lý do thất bại nếu có
}

