package com.smartcinema.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeatDTO {
    private Long id;
    private Long showtimeId;
    private Integer rowNum;
    private Integer seatNumber;
    private String status;
    private String seatType;

    public Integer getRowNumber() {
        return rowNum;
    }

    public void setRowNumber(Integer rowNumber) {
        this.rowNum = rowNumber;
    }

    public String getSeatLabel() {
        return "Hang " + (char) ('A' + rowNum - 1) + seatNumber;
    }
}
