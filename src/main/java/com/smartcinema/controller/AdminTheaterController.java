package com.smartcinema.controller;

import com.smartcinema.dto.TheaterDTO;
import com.smartcinema.service.TheaterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/theaters")
@RequiredArgsConstructor
public class AdminTheaterController {

    private final TheaterService theaterService;

    @GetMapping
    public String listTheaters(Model model) {
        List<TheaterDTO> theaters = theaterService.getAllTheaters();
        model.addAttribute("theaters", theaters);
        model.addAttribute("pageTitle", "Quản Lý Phòng Chiếu");
        return "admin/theaters/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("theater", new TheaterDTO());
        model.addAttribute("pageTitle", "Thêm Phòng Chiếu");
        return "admin/theaters/form";
    }

    @PostMapping
    public String saveTheater(@ModelAttribute TheaterDTO theaterDTO, Model model) {
        try {
            theaterService.createTheater(theaterDTO);
            return "redirect:/admin/theaters";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("theater", theaterDTO);
            model.addAttribute("pageTitle", "Thêm Phòng Chiếu");
            return "admin/theaters/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        TheaterDTO theater = theaterService.getTheaterById(id);
        model.addAttribute("theater", theater);
        model.addAttribute("pageTitle", "Sửa Phòng Chiếu");
        return "admin/theaters/form";
    }

    @PostMapping("/{id}")
    public String updateTheater(@PathVariable Long id, @ModelAttribute TheaterDTO theaterDTO, Model model) {
        try {
            theaterService.updateTheater(id, theaterDTO);
            return "redirect:/admin/theaters";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("theater", theaterDTO);
            model.addAttribute("pageTitle", "Sửa Phòng Chiếu");
            return "admin/theaters/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteTheater(@PathVariable Long id, RedirectAttributes ra) {
        try {
            theaterService.deleteTheater(id);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/theaters";
    }
}
