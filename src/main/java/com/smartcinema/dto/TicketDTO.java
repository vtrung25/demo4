package com.smartcinema.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketDTO {
    private Long id;
    private Long bookingId;
    private Long seatId;
    private String seatLabel;
    private Double price;
    private String ticketCode;
    private String status;
}

