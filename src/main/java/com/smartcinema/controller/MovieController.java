package com.smartcinema.controller;

import com.smartcinema.dto.MovieDTO;
import com.smartcinema.dto.ShowtimeDTO;
import com.smartcinema.service.MovieService;
import com.smartcinema.service.ShowtimeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;
    private final ShowtimeService showtimeService;

    @GetMapping
    public String listMovies(Model model) {
        List<MovieDTO> movies = movieService.getAvailableMovies();
        model.addAttribute("movies", movies);
        return "customer/movies/list";
    }

    @GetMapping("/{id}")
    public String viewMovieDetails(@PathVariable Long id, Model model) {
        MovieDTO movie = movieService.getMovieById(id);
        List<ShowtimeDTO> showtimes = showtimeService.getShowtimesByMovieId(id);
        
        model.addAttribute("movie", movie);
        model.addAttribute("showtimes", showtimes);
        return "customer/movies/details";
    }
}

