package com.smartcinema.controller;

import com.smartcinema.dto.PasswordChangeRequest;
import com.smartcinema.dto.ProfileUpdateRequest;
import com.smartcinema.entity.User;
import com.smartcinema.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;

    @GetMapping
    public String viewProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.getUserByUsername(userDetails.getUsername());
        model.addAttribute("user", user);
        
        // Populate update form with current data
        ProfileUpdateRequest updateReq = ProfileUpdateRequest.builder()
                .fullName(user.getProfile() != null ? user.getProfile().getFullName() : "")
                .email(user.getEmail())
                .phone(user.getProfile() != null ? user.getProfile().getPhone() : "")
                .build();
        model.addAttribute("profileRequest", updateReq);
        model.addAttribute("passwordRequest", new PasswordChangeRequest());
        
        return "profile";
    }

    @PostMapping("/update")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                @ModelAttribute("profileRequest") ProfileUpdateRequest request,
                                RedirectAttributes ra) {
        try {
            userService.updateProfile(userDetails.getUsername(), request);
            ra.addFlashAttribute("success", "Cập nhật hồ sơ thành công!");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Đã có lỗi xảy ra khi cập nhật hồ sơ");
        }
        return "redirect:/profile";
    }

    @PostMapping("/change-password")
    public String changePassword(@AuthenticationPrincipal UserDetails userDetails,
                                 @ModelAttribute("passwordRequest") PasswordChangeRequest request,
                                 RedirectAttributes ra) {
        try {
            userService.changePassword(userDetails.getUsername(), request);
            ra.addFlashAttribute("success", "Đổi mật khẩu thành công!");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Đã có lỗi xảy ra khi đổi mật khẩu");
        }
        return "redirect:/profile";
    }
}
