package com.smartcinema.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "theaters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Theater {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(nullable = false)
    private Integer numRows;

    @Column(nullable = false)
    private Integer seatsPerRow;

    @Column(length = 500)
    private String description;

    @lombok.Builder.Default
    private Integer cleaningTimeMinutes = 15; // Thời gian dọn phòng (phút)

    @CreationTimestamp
    private LocalDateTime createdAt;
}



