package de.thb.crazyhorseracing.controller;

import de.thb.crazyhorseracing.entity.Player;
import de.thb.crazyhorseracing.entity.game.Game;
import de.thb.crazyhorseracing.entity.game.HorseType;
import de.thb.crazyhorseracing.entity.response.MessageResponse;
import de.thb.crazyhorseracing.repository.HorseTypeProvider;
import de.thb.crazyhorseracing.service.GameManager;
import de.thb.crazyhorseracing.service.PlayerManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PlayerAPI {
    private final GameManager gameManager;
    private final PlayerManager playerManager;
    private final HorseTypeProvider horseTypeProvider;

    public PlayerAPI(GameManager gameManager, PlayerManager playerManager, HorseTypeProvider horseTypeProvider) {
        this.gameManager = gameManager;
        this.playerManager = playerManager;
        this.horseTypeProvider = horseTypeProvider;
    }

    @PostMapping("/api/player/login")
    public String login(@RequestParam("login_other") String login, @RequestParam("password_other") String password, HttpServletResponse response, RedirectAttributes redirectAttributes) {
        MessageResponse messageResponse = playerManager.login(login, password, response);
        if (messageResponse.success()) {
            redirectAttributes.addFlashAttribute("success", messageResponse.message());
        } else {
            redirectAttributes.addFlashAttribute("error", messageResponse.message());
        }

        return "redirect:/account";
    }

    @PostMapping("/api/player/set_login_password")
    public String setNickname(@RequestParam("login") String login, @RequestParam("password") String password, HttpServletRequest request, HttpServletResponse response, RedirectAttributes redirectAttributes) {
        Player player = playerManager.getOrCreatePlayer(request, response);

        MessageResponse messageResponse = playerManager.setPlayerLoginPassword(player, login, password);
        if (messageResponse.success()) {
            redirectAttributes.addFlashAttribute("success", messageResponse.message());
        } else {
            redirectAttributes.addFlashAttribute("error", messageResponse.message());
        }

        return "redirect:/account";
    }

    @PostMapping("/api/player/set_nickname")
    public String setNickname(@RequestParam("nickname") String nickname, HttpServletRequest request, HttpServletResponse response, RedirectAttributes redirectAttributes) {
        Player player = playerManager.getOrCreatePlayer(request, response);

        MessageResponse messageResponse = playerManager.setPlayerNickname(player, nickname);
        if (messageResponse.success()) {
            redirectAttributes.addFlashAttribute("success", messageResponse.message());
        } else {
            redirectAttributes.addFlashAttribute("error", messageResponse.message());
        }

        return "redirect:/account";
    }

    @PostMapping("/api/player/start_game")
    public String startGame(@RequestParam("selectedHorseType") long selectedHorseType, HttpServletRequest request, HttpServletResponse response, RedirectAttributes redirectAttributes) {
        Player player = playerManager.getOrCreatePlayer(request, response);
        HorseType horseType = horseTypeProvider.getHorseById(selectedHorseType);
        Game game = gameManager.getJoinOrCreateGame(player, horseType);
        return "redirect:/game/" + game.id;
    }
}
