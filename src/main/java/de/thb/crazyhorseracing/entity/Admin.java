package de.thb.crazyhorseracing.entity;

import de.thb.crazyhorseracing.service.PasswordHasher;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
public class Admin {
    @Getter
    @Setter
    @Id
    private String email;

    @Getter
    @Setter
    private String passwordHash;

    @Getter
    @Setter
    private String AdminAuthCookie;

    @Getter
    @Setter
    private String emailResetCode;

    @Getter
    @Setter
    private Instant emailResetCodeExpiration;

    protected Admin() {}

    public void ensureAdminAuthCookieExists() {
        if (AdminAuthCookie == null) {
            this.AdminAuthCookie = UUID.randomUUID().toString();
        }
    }

    public void setPassword(String password) {
        this.passwordHash = PasswordHasher.encode(password);
    }

    public boolean doesPasswordMatch(String password) {
        if (passwordHash == null) return false;
        return PasswordHasher.matches(password, passwordHash);
    }

    public static void addAdminAuthCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie("AdminAuthCookie", token);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24 * 7);
        response.addCookie(cookie);
    }

    public void addAdminAuthCookie(HttpServletResponse response) {
        ensureAdminAuthCookieExists();
        addAdminAuthCookie(response, AdminAuthCookie);
    }

    public void deleteEmailResetCode() {
        emailResetCode = null;
        emailResetCodeExpiration = null;
    }

    public void updateEmailResetCode() {
        if (emailResetCode == null) return;

        if (emailResetCodeExpiration == null || Instant.now().isAfter(emailResetCodeExpiration)) {
            deleteEmailResetCode();
        }
    }

    public String _getEmailResetCode() {
        updateEmailResetCode();
        return emailResetCode;
    }

    private void sendEmailResetCode() {
        if (emailResetCode == null) return;
        // README
        // We can't implement this function, since that requires hooking up an actual email address, and that's outside the scope of the app. Hence, here's a way for the one running the app to see the code.
        System.out.println("Email reset code for " + email + ": " + emailResetCode);
        System.out.println("Please use it at localhost:8080/admin/reset_password");
    }

    public boolean generateEmailResetCode() {
        updateEmailResetCode();
        if (emailResetCode != null) return false;
        emailResetCode = UUID.randomUUID().toString();
        emailResetCodeExpiration = Instant.now().plusSeconds(60 * 60 * 24 * 2); // 2 day expiration
        sendEmailResetCode();
        return true;
    }

}
