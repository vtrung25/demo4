package com.smartcinema.controller;

import com.smartcinema.dto.TicketDTO;
import com.smartcinema.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketAPIController {

    private final TicketService ticketService;

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<?> getTicketsByBooking(@PathVariable Long bookingId) {
        try {
            List<TicketDTO> tickets = ticketService.getTicketsByBookingId(bookingId);
            return ResponseEntity.ok(tickets);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{ticketCode}")
    public ResponseEntity<?> getTicketByCode(@PathVariable String ticketCode) {
        try {
            TicketDTO ticket = ticketService.getTicketByCode(ticketCode);
            return ResponseEntity.ok(ticket);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{ticketCode}/use")
    public ResponseEntity<?> useTicket(@PathVariable String ticketCode) {
        try {
            TicketDTO ticket = ticketService.validateAndUseTicket(ticketCode);
            return ResponseEntity.ok(Map.of("message", "Vé hợp lệ", "ticket", ticket));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}

