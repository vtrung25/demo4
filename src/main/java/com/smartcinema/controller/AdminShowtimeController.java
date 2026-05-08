package com.smartcinema.controller;

import com.smartcinema.dto.MovieDTO;
import com.smartcinema.dto.ShowtimeDTO;
import com.smartcinema.dto.TheaterDTO;
import com.smartcinema.service.MovieService;
import com.smartcinema.service.ShowtimeService;
import com.smartcinema.service.TheaterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/showtimes")
@RequiredArgsConstructor
public class AdminShowtimeController {

    private final ShowtimeService showtimeService;
    private final MovieService movieService;
    private final TheaterService theaterService;

    @GetMapping
    public String listShowtimes(Model model) {
        List<ShowtimeDTO> showtimes = showtimeService.getAllShowtimes();
        model.addAttribute("showtimes", showtimes);
        model.addAttribute("pageTitle", "Quản Lý Suất Chiếu");
        return "admin/showtimes/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("showtime", new ShowtimeDTO());
        model.addAttribute("pageTitle", "Thêm Suất Chiếu");
        populateFormOptions(model, true);
        return "admin/showtimes/form";
    }

    @PostMapping
    public String saveShowtime(@ModelAttribute ShowtimeDTO showtimeDTO, Model model) {
        try {
            showtimeService.createShowtime(showtimeDTO);
            return "redirect:/admin/showtimes";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("showtime", showtimeDTO);
            model.addAttribute("pageTitle", "Thêm Suất Chiếu");
            populateFormOptions(model, true);
            return "admin/showtimes/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        ShowtimeDTO showtime = showtimeService.getShowtimeById(id);
        model.addAttribute("showtime", showtime);
        model.addAttribute("pageTitle", "Sửa Suất Chiếu");
        populateFormOptions(model, false);
        return "admin/showtimes/form";
    }

    @PostMapping("/{id}")
    public String updateShowtime(@PathVariable Long id,
                                 @ModelAttribute ShowtimeDTO showtimeDTO,
                                 Model model) {
        showtimeDTO.setId(id);
        try {
            showtimeService.updateShowtime(id, showtimeDTO);
            return "redirect:/admin/showtimes";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("showtime", showtimeDTO);
            model.addAttribute("pageTitle", "Sửa Suất Chiếu");
            populateFormOptions(model, false);
            return "admin/showtimes/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteShowtime(@PathVariable Long id, RedirectAttributes ra) {
        try {
            showtimeService.deleteShowtime(id);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/showtimes";
    }

    @GetMapping("/{id}/seats")
    public String viewSeats(@PathVariable Long id, Model model) {
        ShowtimeDTO showtime = showtimeService.getShowtimeById(id);
        model.addAttribute("showtime", showtime);
        model.addAttribute("pageTitle", "Bản Đồ Ghế - " + showtime.getMovieTitle());
        return "admin/showtimes/seats";
    }

    private void populateFormOptions(Model model, boolean creating) {
        List<MovieDTO> movies = creating ? movieService.getAvailableMovies() : movieService.getAllMovies();
        List<TheaterDTO> theaters = theaterService.getAllTheaters();
        model.addAttribute("movies", movies);
        model.addAttribute("theaters", theaters);
    }
}
