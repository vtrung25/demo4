package com.smartcinema.controller;

import com.smartcinema.dto.GenreDTO;
import com.smartcinema.dto.MovieDTO;
import com.smartcinema.service.GenreService;
import com.smartcinema.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/movies")
@RequiredArgsConstructor
public class AdminMovieController {

    private final MovieService movieService;
    private final GenreService genreService;

    @GetMapping
    public String listMovies(Model model) {
        List<MovieDTO> movies = movieService.getAllMovies();
        model.addAttribute("movies", movies);
        model.addAttribute("pageTitle", "Quản Lý Phim");
        return "admin/movies/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        List<GenreDTO> genres = genreService.getAllGenres();
        model.addAttribute("genres", genres);
        model.addAttribute("movie", new MovieDTO());
        model.addAttribute("pageTitle", "Thêm Phim Mới");
        return "admin/movies/form";
    }

    @PostMapping
    public String saveMovie(@ModelAttribute MovieDTO movieDTO, Model model) {
        try {
            movieService.createMovie(movieDTO);
            return "redirect:/admin/movies";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("genres", genreService.getAllGenres());
            model.addAttribute("movie", movieDTO);
            model.addAttribute("pageTitle", "Thêm Phim Mới");
            return "admin/movies/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        MovieDTO movie = movieService.getMovieById(id);
        List<GenreDTO> genres = genreService.getAllGenres();
        model.addAttribute("movie", movie);
        model.addAttribute("genres", genres);
        model.addAttribute("pageTitle", "Sửa Phim");
        return "admin/movies/form";
    }

    @PostMapping("/{id}")
    public String updateMovie(@PathVariable Long id, @ModelAttribute MovieDTO movieDTO, Model model) {
        try {
            movieService.updateMovie(id, movieDTO);
            return "redirect:/admin/movies";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("genres", genreService.getAllGenres());
            model.addAttribute("movie", movieDTO);
            model.addAttribute("pageTitle", "Sửa Phim");
            return "admin/movies/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteMovie(@PathVariable Long id, RedirectAttributes ra) {
        try {
            movieService.deleteMovie(id);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/movies";
    }
}
