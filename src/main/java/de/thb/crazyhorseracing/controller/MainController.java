package de.thb.crazyhorseracing.controller;

import de.thb.crazyhorseracing.entity.game.Game;
import de.thb.crazyhorseracing.entity.Player;
import de.thb.crazyhorseracing.repository.HorseTypeProvider;
import de.thb.crazyhorseracing.service.GameManager;
import de.thb.crazyhorseracing.service.PlayerManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class MainController {
    private final GameManager gameManager;
    private final PlayerManager playerManager;
    private final HorseTypeProvider horseTypeProvider;

    public MainController(GameManager gameManager, PlayerManager playerManager, HorseTypeProvider horseTypeProvider) {
        this.gameManager = gameManager;
        this.playerManager = playerManager;
        this.horseTypeProvider = horseTypeProvider;
    }

    @GetMapping("/")
    public String home(Model model, HttpServletRequest request, HttpServletResponse response) {
        Player player = playerManager.getOrCreatePlayer(request, response);
        model.addAttribute("player", player);
        model.addAttribute("horses", horseTypeProvider.getHorseTypes());

        boolean hasActiveGame = gameManager.playerHasGame(player);
        model.addAttribute("hasActiveGame", hasActiveGame);
        if (hasActiveGame) {
            model.addAttribute("activeGameId", gameManager.getGameByPlayer(player).id);
        }

        return "home";
    }

    @GetMapping("/game/{id}")
    public String game(@PathVariable int id, Model model, HttpServletRequest request, HttpServletResponse response) {
        Player player = playerManager.getOrCreatePlayer(request, response);
        Game game = gameManager.getGameByID(id);

        if (game == null) {
            return "redirect:/";
        } else if (!game.isPlayerAllowed(player)) {
            return "redirect:/";
        }

        model.addAttribute("player", player);
        model.addAttribute("levelImage", game.map.imagePath()); // populate the game (image)
        model.addAttribute("horseSizeMultiplier", game.map.horseSize());
        model.addAttribute("gameId", game.id);
        model.addAttribute("UUID", player.getUUID());

        return "game";
    }

    @GetMapping("/account")
    public String account(Model model, HttpServletRequest request, HttpServletResponse response) {
        Player player = playerManager.getOrCreatePlayer(request, response);

        model.addAttribute("player", player);
        model.addAttribute("nickname", player.getNickname());
        model.addAttribute("login", player.getLogin());
        model.addAttribute("password", player.getPasswordHash() != null ? "password" : "");

        return "account";
    }

    @GetMapping("/level_creator")
    public String level_creator() {
        return "level_creator";
    }

    @GetMapping("/horse_creator")
    public String horse_creator() { return "horse_creator"; }
}