package com.smartcinema.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingDTO {
    private Long id;
    private Long userId;
    private Long showtimeId;
    private Double totalPrice;
    private String status;
    private Set<Long> seatIds;
    @Builder.Default
    private Set<String> seatLabels = new LinkedHashSet<>();
    private String movieTitle;
    private String movieImageUrl;
    private String theaterName;
    private LocalDateTime startTime;
    private LocalDateTime createdAt;

    public String getSeatLabelsDisplay() {
        return seatLabels == null || seatLabels.isEmpty() ? "-" : String.join(", ", seatLabels);
    }
}
