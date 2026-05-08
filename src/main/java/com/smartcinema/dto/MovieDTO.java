package com.smartcinema.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovieDTO {
    private Long id;
    private String title;
    private String originalTitle;
    private String description;
    private String posterImageUrl;
    private String trailerUrl;
    private LocalDate releaseDate;
    private Integer durationMinutes;
    private String director;
    private String cast;
    private String rated;
    private String status;
    private Double rating;
    private Set<Long> genreIds;
    @Builder.Default
    private Set<String> genreNames = new LinkedHashSet<>();
}
