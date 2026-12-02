package de.thb.crazyhorseracing.controller;

import de.thb.crazyhorseracing.service.AdminManager;
import de.thb.crazyhorseracing.entity.response.MessageResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminAPI {
    private final AdminManager adminManager;
    public AdminAPI(AdminManager adminManager) {
        this.adminManager = adminManager;
    }

    @PostMapping("/api/admin/login")
    public String login(@RequestParam("email") String email, @RequestParam("password") String password, HttpServletResponse response, RedirectAttributes redirectAttributes) {
        MessageResponse messageResponse = adminManager.login(email, password, response);
        if (messageResponse.success()) {
            redirectAttributes.addFlashAttribute("success", messageResponse.message());
        } else {
            redirectAttributes.addFlashAttribute("error", messageResponse.message());
        }
        return "redirect:/admin/login";
    }

    @PostMapping("/api/admin/reset_password_request")
    public String reset_password_request(@RequestParam("email") String email, RedirectAttributes redirectAttributes) {
        MessageResponse response = adminManager.resetPasswordRequest(email);
        if (response.success()) {
            redirectAttributes.addFlashAttribute("success", response.message());
        } else {
            redirectAttributes.addFlashAttribute("error", response.message());
        }
        return "redirect:/admin/login";
    }

    @PostMapping("/api/admin/reset_password")
    public String reset_password(@RequestParam("reset_code") String resetCode, @RequestParam("password") String password, RedirectAttributes redirectAttributes) {
        MessageResponse response = adminManager.resetPassword(resetCode, password);
        if (response.success()) {
            redirectAttributes.addFlashAttribute("success", response.message());
        } else {
            redirectAttributes.addFlashAttribute("error", response.message());
        }
        return "redirect:/admin/login";
    }
}
