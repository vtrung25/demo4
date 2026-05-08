package com.smartcinema.controller;

import com.smartcinema.service.BookingService;
import com.smartcinema.service.MovieService;
import com.smartcinema.service.ShowtimeService;
import com.smartcinema.service.TheaterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final MovieService movieService;
    private final TheaterService theaterService;
    private final ShowtimeService showtimeService;
    private final BookingService bookingService;

    @GetMapping("/")
    public String home() {
        return "redirect:/movies";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("pageTitle", "Admin Dashboard");
        model.addAttribute("movieCount",  movieService.getAllMovies().size());
        model.addAttribute("theaterCount", theaterService.getAllTheaters().size());
        model.addAttribute("showtimeCount", showtimeService.getAllShowtimes().size());
        model.addAttribute("bookingCount",  bookingService.getAllBookings().size());
        return "admin/dashboard";
    }
}
