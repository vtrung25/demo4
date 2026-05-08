package com.smartcinema.controller;

import com.smartcinema.dto.ShowtimeDTO;
import com.smartcinema.service.ShowtimeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/showtimes")
@RequiredArgsConstructor
public class ShowtimeAPIController {

    private final ShowtimeService showtimeService;

    @GetMapping
    public ResponseEntity<?> getAllShowtimes() {
        try {
            List<ShowtimeDTO> showtimes = showtimeService.getAllShowtimes();
            return ResponseEntity.ok(showtimes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/available")
    public ResponseEntity<?> getAvailableShowtimes() {
        try {
            List<ShowtimeDTO> showtimes = showtimeService.getAvailableShowtimes();
            return ResponseEntity.ok(showtimes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<?> getShowtimesByMovie(@PathVariable Long movieId) {
        try {
            List<ShowtimeDTO> showtimes = showtimeService.getShowtimesByMovieId(movieId);
            return ResponseEntity.ok(showtimes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/check-conflict")
    public ResponseEntity<?> checkConflict(
        @RequestParam Long theaterId,
        @RequestParam String startTime,
        @RequestParam String endTime,
        @RequestParam(required = false) Long excludeId
    ) {
        try {
            showtimeService.validateTheaterConflict(
                theaterId,
                LocalDateTime.parse(startTime),
                LocalDateTime.parse(endTime),
                excludeId
            );
            return ResponseEntity.ok(Map.of("hasConflict", false, "message", "Khong co xung dot"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(Map.of("hasConflict", true, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
