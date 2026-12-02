package de.thb.crazyhorseracing.service;

import de.thb.crazyhorseracing.entity.Player;
import de.thb.crazyhorseracing.repository.PlayerRepository;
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
public class PlayerManager {
    private final PlayerRepository playerRepository;
    @Getter
    private List<Player> players;

    public PlayerManager(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
        this.players = new ArrayList<>();
    }

    @PostConstruct
    private void init() {
        players = (List<Player>) playerRepository.findAll();
    }

    public Player getPlayerByLogin(String login) {
        if (login == null) return null;
        return players.stream().filter(player -> login.equals(player.getLogin())).findFirst().orElse(null);
    }

    public Player getPlayerByUUID(String uuid) {
        if (uuid == null) return null;
        return players.stream().filter(player -> uuid.equals(player.getUUID())).findFirst().orElse(null);
    }

    public Player getPlayerByAuthCookie(String AuthCookie) {
        if (AuthCookie == null) return null;
        return players.stream().filter(player -> AuthCookie.equals(player.getAuthCookie())).findFirst().orElse(null);
    }

    public Player getPlayerByAuthCookie(HttpServletRequest request) {
        return getPlayerByAuthCookie(getAuthCookie(request));
    }

    public String getAuthCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        Cookie AuthCookie = Arrays.stream(cookies).filter(cookie -> "AuthCookie".equals(cookie.getName())).findFirst().orElse(null);
        if (AuthCookie == null) return null;
        return AuthCookie.getValue();
    }

    public boolean canSetLogin(Player player, String login) {
        Player playerWithLogin = getPlayerByLogin(login);
        return (playerWithLogin == null) || (playerWithLogin.equals(player));
    }

    private Player createPlayer(String AuthCookie) {
        Player player = new Player(AuthCookie);
        players.add(player);
        playerRepository.save(player);
        return player;
    }

    private Player createPlayer(HttpServletRequest request, HttpServletResponse response) {
        String AuthCookie = getAuthCookie(request);
        Player player = createPlayer(AuthCookie);
        player.addAuthCookie(response);
        return player;
    }

    public Player getOrCreatePlayer(HttpServletRequest request, HttpServletResponse response) {
        Player player = getPlayerByAuthCookie(request);
        if (player != null) return player;
        return createPlayer(request, response);
    }

    public MessageResponse setPlayerNickname(Player player, String nickname) {
        if (nickname == null || nickname.isEmpty()) {
            return new MessageResponse(false, "Nickname can't be empty");
        } else if (nickname.length() > 30) {
            return new MessageResponse(false, "Nickname too long");
        }

        player.setNickname(nickname);
        playerRepository.save(player);
        return new MessageResponse(true, "Nickname has been set");
    }

    public MessageResponse setPlayerLogin(Player player, String login) {
        if (login == null || login.isEmpty()) {
            return new MessageResponse(false, "Login can't be empty");
        }

        if (!canSetLogin(player, login)) return new MessageResponse(false, "Login is already taken");

        player.setLogin(login);
        playerRepository.save(player);

        return new MessageResponse(true, "Login has been set");
    }

    public MessageResponse setPlayerPassword(Player player, String password) {
        if (password == null || password.isEmpty()) {
            return new MessageResponse(false, "Password can't be empty");
        }

        player.setPasswordHash(PasswordHasher.encode(password));
        playerRepository.save(player);
        return new MessageResponse(true, "Password has been set");
    }

    public MessageResponse setPlayerLoginPassword(Player player, String login, String password) {
        if (login == null || login.isEmpty()) {
            return new MessageResponse(false, "Login can't be empty");
        }

        if (password == null || password.isEmpty()) {
            return new MessageResponse(false, "Password can't be empty");
        }

        MessageResponse setLoginResponse = setPlayerLogin(player, login);
        if (!setLoginResponse.success()) return setLoginResponse;

        MessageResponse setPasswordResponse = setPlayerPassword(player, password);
        if (!setPasswordResponse.success()) return setPasswordResponse;

        return new MessageResponse(true, "Login and password successfully set");
    }

    public MessageResponse login(String login, String password, HttpServletResponse response) {
        if (login == null || login.isEmpty()) {
            return new MessageResponse(false, "Login can't be empty");
        } else if (password == null || password.isEmpty()) {
            return new MessageResponse(false, "Password can't be empty");
        }

        Player player = getPlayerByLogin(login);
        if (player == null) {
            return new MessageResponse(false, "Player not found");
        }

        if (!player.doesPasswordMatch(password)) {
            return new MessageResponse(false, "Wrong password");
        }

        player.addAuthCookie(response);
        playerRepository.save(player);

        return new MessageResponse(true, "Successfully logged in");
    }

    // Used by admins to change specific stuff about players
    // Change the nickname/login in case they are offensive
    // Change the wins/played games in case the player cheated somehow
    // Change the permanent/temporary VIP status in case some glitch caused it to have the wrong value
    public void updatePlayer(Player playerToUpdate, Player updatedFields) {
        if (playerToUpdate == null || updatedFields == null) return;

        setPlayerLogin(playerToUpdate, updatedFields.getLogin());
        setPlayerNickname(playerToUpdate, updatedFields.getNickname());
        playerToUpdate.setWins(updatedFields.getWins());
        playerToUpdate.setPlayedGames(updatedFields.getPlayedGames());
        playerToUpdate.setPermanentVIP(updatedFields.isPermanentVIP());
        playerToUpdate.setTemporaryVIPEndingTime(updatedFields.getTemporaryVIPEndingTime());

        playerRepository.save(playerToUpdate);
    }

    // Used by admins to delete player accounts in case the player is extremely disruptive or offensive
    public void deletePlayer(Player player) {
        players.remove(player);
        playerRepository.delete(player);
    }
}
