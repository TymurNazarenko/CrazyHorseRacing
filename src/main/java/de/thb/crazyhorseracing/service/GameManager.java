package de.thb.crazyhorseracing.service;

import de.thb.crazyhorseracing.entity.game.GameMap;
import de.thb.crazyhorseracing.entity.game.Game;
import de.thb.crazyhorseracing.entity.Player;
import de.thb.crazyhorseracing.entity.game.HorseType;
import de.thb.crazyhorseracing.repository.GameMapProvider;
import de.thb.crazyhorseracing.repository.PlayerRepository;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class GameManager {
    private final ThreadPoolTaskExecutor executor;
    private final TaskScheduler scheduler;
    private final List<Game> games;
    private final GameMapProvider maps;
    private final PlayerRepository playerRepository;

    public GameManager(GameMapProvider maps, ThreadPoolTaskExecutor executor, TaskScheduler scheduler, PlayerRepository playerRepository) {
        this.executor = executor;
        this.scheduler = scheduler;
        this.maps = maps;
        this.games = new ArrayList<>();
        this.playerRepository = playerRepository;
    }

    public Game getGameByID(int id) {
        return games.stream().filter(game -> game.id == id).findFirst().orElse(null);
    }

    public Game getGameByPlayer(Player player) {
        if (player == null) return null;
        return games.stream().filter(game -> game.hasPlayer(player)).findFirst().orElse(null);
    }

    public boolean playerHasGame(Player player) {
        return getGameByPlayer(player) != null;
    }

    public void savePlayers(List<Player> players) {
        playerRepository.saveAll(players);
    }

    public void onGameDestroyed(Game game) {
        savePlayers(game.getPlayers());
        removeGame(game);
    }

    private Game createGame(GameMap gameMap, int minPlayers, int maxPlayers, Player player, HorseType horseType) {
        minPlayers = Math.min(minPlayers, gameMap.maxPlayers());
        maxPlayers = Math.min(maxPlayers, gameMap.maxPlayers());
        Game game = new Game(gameMap, minPlayers, maxPlayers, executor, scheduler, this::onGameDestroyed);
        game.addPlayer(player, horseType);
        games.add(game);
        return game;
    }

    public Game joinSuitableGame(Player player, HorseType horseType) {
        for (Game game : games) {
            if (game.canAddPlayer(player)) {
                game.addPlayer(player, horseType);
                return game;
            }
        }
        return null;
    }

    public Game getJoinOrCreateGame(Player player, HorseType horseType) {
        Game existingGame = getGameByPlayer(player);
        if (existingGame != null) return existingGame;

        Game joinedGame = joinSuitableGame(player, horseType);
        if (joinedGame != null) return joinedGame;

        return createGame(maps.getRandomMap(), 2, 99, player, horseType);
    }

    public List<Game> getGames() {
        return new ArrayList<>(games);
    }

    public void removeGame(Game game) {
        games.remove(game);
    }
}
