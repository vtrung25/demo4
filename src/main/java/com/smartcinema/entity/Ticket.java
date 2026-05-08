package com.smartcinema.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets", uniqueConstraints = @UniqueConstraint(columnNames = {"seat_id", "booking_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false, unique = true, length = 50)
    private String ticketCode; // Mã vé

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status; // VALID, USED, CANCELLED

    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime usedAt; // Khi sử dụng
}

