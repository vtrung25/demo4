package com.smartcinema.controller;

import com.smartcinema.dto.SeatDTO;
import com.smartcinema.service.SeatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seats")
@RequiredArgsConstructor
public class SeatAPIController {

    private final SeatService seatService;

    @GetMapping("/{showtimeId}")
    public ResponseEntity<?> getSeatsForShowtime(@PathVariable Long showtimeId) {
        try {
            List<SeatDTO> seats = seatService.getSeatsForShowtime(showtimeId);
            return ResponseEntity.ok(seats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{showtimeId}/available")
    public ResponseEntity<?> getAvailableSeats(@PathVariable Long showtimeId) {
        try {
            List<SeatDTO> seats = seatService.getAvailableSeats(showtimeId);
            return ResponseEntity.ok(seats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{showtimeId}/check/{seatId}")
    public ResponseEntity<?> checkSeatAvailable(@PathVariable Long showtimeId, @PathVariable Long seatId) {
        try {
            boolean available = seatService.isSeatAvailable(seatId);
            return ResponseEntity.ok(Map.of("available", available, "seatId", seatId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}

