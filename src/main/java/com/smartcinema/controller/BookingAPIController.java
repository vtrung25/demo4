package com.smartcinema.controller;

import com.smartcinema.dto.BookingDTO;
import com.smartcinema.dto.TicketDTO;
import com.smartcinema.service.BookingService;
import com.smartcinema.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingAPIController {

    private final BookingService bookingService;
    private final TicketService ticketService;

    @PostMapping("/create")
    public ResponseEntity<?> createBooking(
        @RequestParam Long userId,
        @RequestParam Long showtimeId,
        @RequestBody Set<Long> seatIds) {
        
        try {
            BookingDTO booking = bookingService.createBooking(userId, showtimeId, seatIds);
            return ResponseEntity.ok(booking);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<?> getBooking(@PathVariable Long bookingId) {
        try {
            BookingDTO booking = bookingService.getBookingById(bookingId);
            List<TicketDTO> tickets = ticketService.getTicketsByBookingId(bookingId);
            return ResponseEntity.ok(Map.of("booking", booking, "tickets", tickets));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{showtimeId}/available-seats")
    public ResponseEntity<?> getAvailableSeatsCount(@PathVariable Long showtimeId) {
        try {
            Integer count = bookingService.getAvailableSeatsCount(showtimeId);
            boolean isFull = bookingService.isShowtimeFull(showtimeId);
            return ResponseEntity.ok(Map.of("available", count, "isFull", isFull));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<?> cancelBooking(
        @PathVariable Long bookingId,
        @RequestParam String reason) {
        
        try {
            bookingService.cancelBooking(bookingId, reason);
            return ResponseEntity.ok(Map.of("success", "Hủy đặt vé thành công"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}

