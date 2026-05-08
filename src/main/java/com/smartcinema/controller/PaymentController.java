package com.smartcinema.controller;

import com.smartcinema.dto.BookingDTO;
import com.smartcinema.dto.TransactionDTO;
import com.smartcinema.security.CustomUserDetailsService;
import com.smartcinema.service.BookingService;
import com.smartcinema.service.TicketService;
import com.smartcinema.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final TransactionService transactionService;
    private final BookingService bookingService;
    private final TicketService ticketService;
    private final CustomUserDetailsService userDetailsService;

    @GetMapping("/{bookingId}")
    public String paymentForm(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long bookingId,
        Model model
    ) {
        if (!bookingService.isOwnedByUser(bookingId, currentUserId(userDetails))) {
            return "error/access-denied";
        }

        model.addAttribute("booking", bookingService.getBookingById(bookingId));
        return "customer/bookings/payment";
    }

    @PostMapping("/{bookingId}/process")
    public String processPayment(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long bookingId,
        @RequestParam String paymentMethod,
        Model model
    ) {
        if (!bookingService.isOwnedByUser(bookingId, currentUserId(userDetails))) {
            return "error/access-denied";
        }

        try {
            TransactionDTO transaction = transactionService.createTransaction(bookingId, paymentMethod);
            transactionService.processPayment(transaction.getId(), true, null);
            return "redirect:/payment/" + bookingId + "/success";
        } catch (Exception e) {
            model.addAttribute("error", "Loi thanh toan: " + e.getMessage());
            model.addAttribute("booking", bookingService.getBookingById(bookingId));
            return "customer/bookings/payment";
        }
    }

    @GetMapping("/{bookingId}/failed")
    public String paymentFailed(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long bookingId,
        @RequestParam String reason,
        Model model
    ) {
        if (!bookingService.isOwnedByUser(bookingId, currentUserId(userDetails))) {
            return "error/access-denied";
        }

        try {
            List<TransactionDTO> transactions = transactionService.getTransactionsByBookingId(bookingId);
            if (!transactions.isEmpty()) {
                transactionService.processPayment(transactions.get(0).getId(), false, reason);
            }
        } catch (Exception e) {
            model.addAttribute("error", "Loi: " + e.getMessage());
        }

        model.addAttribute("error", "Thanh toan that bai: " + reason);
        model.addAttribute("booking", bookingService.getBookingById(bookingId));
        return "customer/bookings/payment";
    }

    @GetMapping("/{bookingId}/success")
    public String paymentSuccess(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long bookingId,
        Model model
    ) {
        if (!bookingService.isOwnedByUser(bookingId, currentUserId(userDetails))) {
            return "error/access-denied";
        }

        model.addAttribute("booking", bookingService.getBookingById(bookingId));
        model.addAttribute("tickets", ticketService.getTicketsByBookingId(bookingId));
        return "customer/bookings/success";
    }

    @GetMapping("/{bookingId}/cancel")
    public String cancelPayment(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long bookingId
    ) {
        if (!bookingService.isOwnedByUser(bookingId, currentUserId(userDetails))) {
            return "error/access-denied";
        }

        try {
            bookingService.cancelBooking(bookingId, "Người dùng hủy thanh toán");
        } catch (Exception e) {
            // Ignore error if already cancelled
        }
        
        BookingDTO booking = bookingService.getBookingById(bookingId);
        return "redirect:/bookings/showtime/" + booking.getShowtimeId();
    }

    private Long currentUserId(UserDetails userDetails) {
        return userDetailsService.getUserByUsername(userDetails.getUsername()).getId();
    }
}
