package de.thb.crazyhorseracing.controller;

import de.thb.crazyhorseracing.entity.Admin;
import de.thb.crazyhorseracing.service.AdminManager;
import de.thb.crazyhorseracing.service.PlayerManager;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ManagementController {
    private final AdminManager adminManager;

    public ManagementController( AdminManager adminManager) {
        this.adminManager = adminManager;
    }

    @GetMapping("/admin")
    public String managementHome(HttpServletRequest request) {
        Admin admin = adminManager.getAdminByAdminAuthCookie(request);
        if (admin  == null) return "redirect:/admin/login";
        return "admin";
    }

    @GetMapping("/admin/login")
    public String login() {
        return "admin_login";
    }

    @GetMapping("/admin/reset_password")
    public String resetPassword() {
        return "admin_reset_password";
    }

    @GetMapping("/admin/players")
    public String players(HttpServletRequest request) {
        Admin admin = adminManager.getAdminByAdminAuthCookie(request);
        if (admin  == null) return "redirect:/admin/login";
        return "forward:/index.html";
    }

    @GetMapping("/admin/players/{uuid}")
    public String player(HttpServletRequest request) {
        Admin admin = adminManager.getAdminByAdminAuthCookie(request);
        if (admin  == null) return "redirect:/admin/login";
        return "forward:/index.html";
    }
}
