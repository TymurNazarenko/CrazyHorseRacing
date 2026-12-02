package de.thb.crazyhorseracing.service;

import de.thb.crazyhorseracing.entity.Admin;
import de.thb.crazyhorseracing.repository.AdminRepository;
import de.thb.crazyhorseracing.entity.response.MessageResponse;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class AdminManager {
    private final AdminRepository adminRepository;
    @Getter
    private List<Admin> admins;

    public AdminManager(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
        this.admins = new ArrayList<>();
    }

    @PostConstruct
    private void init() {
        admins = (List<Admin>) adminRepository.findAll();
    }

    public Admin getAdminByEmail(String email) {
        if (email == null) return null;
        return admins.stream().filter(admin -> email.equals(admin.getEmail())).findFirst().orElse(null);
    }

    public Admin getAdminByResetCode(String resetCode) {
        if (resetCode == null) return null;
        return admins.stream().filter(admin -> resetCode.equals(admin.getEmailResetCode())).findFirst().orElse(null);
    }

    public Admin getAdminByAdminAuthCookie(String AdminAuthCookie) {
        if (AdminAuthCookie == null) return null;
        return admins.stream().filter(admin -> AdminAuthCookie.equals(admin.getAdminAuthCookie())).findFirst().orElse(null);
    }

    public Admin getAdminByAdminAuthCookie(HttpServletRequest request) {
        String AdminAuthCookie = getAdminAuthCookie(request);
        return getAdminByAdminAuthCookie(AdminAuthCookie);
    }

    public String getAdminAuthCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        Cookie AdminAuthCookie = Arrays.stream(cookies).filter(cookie -> "AdminAuthCookie".equals(cookie.getName())).findFirst().orElse(null);
        if (AdminAuthCookie == null) return null;
        return AdminAuthCookie.getValue();
    }

    public MessageResponse login(String email, String password, HttpServletResponse response) {
        if (email == null || email.isEmpty()) {
            return new MessageResponse(false, "Email can't be empty");
        } else if (password == null || password.isEmpty()) {
            return new MessageResponse(false, "Password can't be empty");
        }

        Admin admin = getAdminByEmail(email);
        if (admin == null) {
            return new MessageResponse(false, "Admin not found");
        }

        if (!admin.doesPasswordMatch(password)) {
            return new MessageResponse(false, "Wrong password");
        }

        admin.addAdminAuthCookie(response);
        adminRepository.save(admin);

        return new MessageResponse(true, "Successfully logged in");
    }

    public MessageResponse resetPasswordRequest(String email) {
        if (email == null || email.isEmpty()) {
            return new MessageResponse(false, "Email can't be empty");
        }

        Admin admin = getAdminByEmail(email);
        if (admin == null) {
            return new MessageResponse(false, "Admin not found");
        }

        boolean generated = admin.generateEmailResetCode();
        if (!generated) {
            return new MessageResponse(false, "Check your E-Mail, there's still an active reset code that was sent it within the last 2 days.");
        }

        adminRepository.save(admin);

        return new MessageResponse(true, "Password reset email sent");
    }

    public MessageResponse resetPassword(String resetCode, String password) {
        if (resetCode == null || resetCode.isEmpty()) {
            return new MessageResponse(false, "Reset code can't be empty");
        } else if (password == null || password.isEmpty()) {
            return new MessageResponse(false, "Password can't be empty");
        }

        Admin admin = getAdminByResetCode(resetCode);
        if (admin == null) {
            return new MessageResponse(false, "Reset code invalid");
        }

        admin.deleteEmailResetCode();
        admin.setPassword(password);
        adminRepository.save(admin);

        return new MessageResponse(true, "Password set successfully");
    }
}
