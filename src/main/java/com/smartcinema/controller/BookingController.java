package com.smartcinema.controller;

import com.smartcinema.dto.BookingDTO;
import com.smartcinema.dto.SeatDTO;
import com.smartcinema.dto.ShowtimeDTO;
import com.smartcinema.security.CustomUserDetailsService;
import com.smartcinema.service.BookingService;
import com.smartcinema.service.SeatService;
import com.smartcinema.service.ShowtimeService;
import com.smartcinema.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final ShowtimeService showtimeService;
    private final SeatService seatService;
    private final TicketService ticketService;
    private final CustomUserDetailsService userDetailsService;

    @GetMapping("/showtime/{showtimeId}")
    public String selectSeats(@PathVariable Long showtimeId, Model model) {
        ShowtimeDTO showtime = showtimeService.getShowtimeById(showtimeId);
        List<SeatDTO> seats = seatService.getSeatsForShowtime(showtimeId);
        boolean isFull = bookingService.isShowtimeFull(showtimeId);
        Integer availableCount = bookingService.getAvailableSeatsCount(showtimeId);

        model.addAttribute("showtime", showtime);
        model.addAttribute("seats", seats);
        model.addAttribute("availableCount", availableCount);
        model.addAttribute("isFull", isFull);
        return "customer/bookings/seats";
    }

    @PostMapping("/create")
    public String createBooking(
        @AuthenticationPrincipal UserDetails userDetails,
        @RequestParam Long showtimeId,
        @RequestParam Set<Long> seatIds,
        Model model
    ) {
        try {
            Long userId = currentUserId(userDetails);
            BookingDTO booking = bookingService.createBooking(userId, showtimeId, seatIds);
            return "redirect:/payment/" + booking.getId();
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("showtime", showtimeService.getShowtimeById(showtimeId));
            model.addAttribute("seats", seatService.getSeatsForShowtime(showtimeId));
            model.addAttribute("availableCount", bookingService.getAvailableSeatsCount(showtimeId));
            model.addAttribute("isFull", bookingService.isShowtimeFull(showtimeId));
            return "customer/bookings/seats";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Đã có lỗi xảy ra: " + e.getMessage());
            model.addAttribute("showtime", showtimeService.getShowtimeById(showtimeId));
            model.addAttribute("seats", seatService.getSeatsForShowtime(showtimeId));
            model.addAttribute("availableCount", bookingService.getAvailableSeatsCount(showtimeId));
            model.addAttribute("isFull", bookingService.isShowtimeFull(showtimeId));
            return "customer/bookings/seats";
        }
    }

    @GetMapping("/my-bookings")
    public String myBookings(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Long userId = currentUserId(userDetails);
        model.addAttribute("bookings", bookingService.getUserBookings(userId));
        return "customer/bookings/my-bookings";
    }

    @GetMapping("/{bookingId}")
    public String viewBookingDetails(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long bookingId,
        Model model
    ) {
        if (!bookingService.isOwnedByUser(bookingId, currentUserId(userDetails))) {
            return "error/access-denied";
        }

        model.addAttribute("booking", bookingService.getBookingById(bookingId));
        model.addAttribute("tickets", ticketService.getTicketsByBookingId(bookingId));
        return "customer/bookings/details";
    }

    private Long currentUserId(UserDetails userDetails) {
        return userDetailsService.getUserByUsername(userDetails.getUsername()).getId();
    }
}
