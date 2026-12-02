package de.thb.crazyhorseracing.entity;

import com.fasterxml.jackson.annotation.JsonView;
import de.thb.crazyhorseracing.service.PasswordHasher;
import de.thb.crazyhorseracing.service.RandomNameGenerator;
import jakarta.persistence.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
public class Player {
    public static class PlayerViews { // TODO: Use these views
        public interface PublicView {}; // Player attributes everyone can see
        public interface OwnView {}; // Player attributes the player itself can see
        public interface AdminView {}; // Player attributes admins can see
    }

    @Getter
    @Setter
    @Id
    @JsonView({PlayerViews.OwnView.class, PlayerViews.PublicView.class, PlayerViews.AdminView.class})
    private String UUID;

    @Getter
    @Setter
    private String AuthCookie;

    // The login+passwordHash combo is an optional way to log in
    @Getter
    @Setter
    @JsonView({PlayerViews.OwnView.class, PlayerViews.AdminView.class})
    private String login;

    @Getter
    @Setter
    private String passwordHash;

    @Getter
    @Setter
    @JsonView({PlayerViews.OwnView.class, PlayerViews.PublicView.class, PlayerViews.AdminView.class})
    private String nickname; // The name which is shown to other users

    @Getter
    @Setter
    @JsonView({PlayerViews.OwnView.class, PlayerViews.PublicView.class, PlayerViews.AdminView.class})
    private int wins;
    @Getter
    @Setter
    @JsonView({PlayerViews.OwnView.class, PlayerViews.PublicView.class, PlayerViews.AdminView.class})
    private int playedGames;

    @Getter
    @Setter
    @JsonView({PlayerViews.OwnView.class, PlayerViews.AdminView.class})
    private boolean isPermanentVIP;

    @Getter
    @Setter
    @JsonView({PlayerViews.OwnView.class, PlayerViews.AdminView.class})
    private Instant temporaryVIPEndingTime;

    @JsonView({PlayerViews.OwnView.class, PlayerViews.PublicView.class, PlayerViews.AdminView.class})
    public boolean isVip() {
        return isPermanentVIP || (temporaryVIPEndingTime != null && temporaryVIPEndingTime.isAfter(Instant.now()));
    }

    public Player(String AuthCookie) {
        this.UUID = java.util.UUID.randomUUID().toString();
        this.AuthCookie = AuthCookie;
        this.nickname = RandomNameGenerator.generateRandomName();
        this.wins = 0;
        this.playedGames = 0;
        this.isPermanentVIP = false;
        this.temporaryVIPEndingTime = null;

        ensureAuthCookieExists();
    }

    protected Player() {}

    public void addWin() {
        wins++;
    }

    public void addGame() {
        playedGames++;
    }

    public boolean doesPasswordMatch(String password) {
        return PasswordHasher.matches(password, passwordHash);
    }

    public void ensureAuthCookieExists() {
        if (AuthCookie == null) {
            this.AuthCookie = java.util.UUID.randomUUID().toString();
        }
    }

    public static void addAuthCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie("AdminAuthCookie", token);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24 * 30);
        response.addCookie(cookie);
    }

    public void addAuthCookie(HttpServletResponse response) {
        ensureAuthCookieExists();
        addAuthCookie(response, AuthCookie);
    }
}
