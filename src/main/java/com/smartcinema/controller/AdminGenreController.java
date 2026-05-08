package com.smartcinema.controller;

import com.smartcinema.dto.GenreDTO;
import com.smartcinema.service.GenreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/genres")
@RequiredArgsConstructor
public class AdminGenreController {

    private final GenreService genreService;

    @GetMapping
    public String listGenres(Model model) {
        List<GenreDTO> genres = genreService.getAllGenres();
        model.addAttribute("genres", genres);
        model.addAttribute("pageTitle", "Quản Lý Thể Loại");
        return "admin/genres/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("genre", new GenreDTO());
        model.addAttribute("pageTitle", "Thêm Thể Loại");
        return "admin/genres/form";
    }

    @PostMapping
    public String saveGenre(@ModelAttribute GenreDTO genreDTO, Model model) {
        try {
            genreService.createGenre(genreDTO);
            return "redirect:/admin/genres";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("pageTitle", "Thêm Thể Loại");
            return "admin/genres/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        GenreDTO genre = genreService.getGenreById(id);
        model.addAttribute("genre", genre);
        model.addAttribute("pageTitle", "Sửa Thể Loại");
        return "admin/genres/form";
    }

    @PostMapping("/{id}")
    public String updateGenre(@PathVariable Long id, @ModelAttribute GenreDTO genreDTO, Model model) {
        try {
            genreService.updateGenre(id, genreDTO);
            return "redirect:/admin/genres";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("genre", genreDTO);
            model.addAttribute("pageTitle", "Sửa Thể Loại");
            return "admin/genres/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteGenre(@PathVariable Long id, RedirectAttributes ra) {
        try {
            genreService.deleteGenre(id);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/genres";
    }
}
