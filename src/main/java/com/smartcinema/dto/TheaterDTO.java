package com.smartcinema.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TheaterDTO {
    private Long id;
    private String name;
    private Integer numRows;
    private Integer seatsPerRow;
    private String description;
    private Integer cleaningTimeMinutes;

    public Integer getRows() {
        return numRows;
    }

    public void setRows(Integer rows) {
        this.numRows = rows;
    }
}
