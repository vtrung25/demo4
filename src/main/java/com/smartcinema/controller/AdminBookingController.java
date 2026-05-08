package com.smartcinema.controller;

import com.smartcinema.dto.BookingDTO;
import com.smartcinema.service.BookingService;
import com.smartcinema.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/bookings")
@RequiredArgsConstructor
public class AdminBookingController {

    private final BookingService bookingService;
    private final TicketService ticketService;

    @GetMapping
    public String listBookings(Model model) {
        model.addAttribute("bookings", bookingService.getAllBookings());
        model.addAttribute("pageTitle", "Quản Lý Đặt Vé");
        return "admin/bookings/list";
    }

    @GetMapping("/{id}")
    public String viewBookingDetails(@PathVariable Long id, Model model) {
        try {
            BookingDTO booking = bookingService.getBookingById(id);
            model.addAttribute("booking", booking);
            model.addAttribute("tickets", ticketService.getTicketsByBookingId(id));
            model.addAttribute("pageTitle", "Chi Tiết Đặt Vé #" + id);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "admin/bookings/details";
    }

    @PostMapping("/{id}/cancel")
    public String cancelBooking(@PathVariable Long id,
                                @RequestParam(defaultValue = "") String reason,
                                RedirectAttributes ra) {
        try {
            bookingService.cancelBooking(id, reason.isBlank() ? "Admin hủy đặt vé" : reason);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/bookings/" + id;
    }
}
