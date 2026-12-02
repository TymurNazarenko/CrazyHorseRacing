package de.thb.crazyhorseracing.entity.game;

import java.util.Collections;
import java.util.List;

public record GameMap(long id, List<Wall> walls, Carrot carrot, int maxPlayers, List<Vec> horseSpawnpoints, String imagePath, double horseSize, double initialRandomVelocity) {
    public GameMap(long id, List<Wall> walls, Carrot carrot, int maxPlayers, List<Vec> horseSpawnpoints, String imagePath, double horseSize, double initialRandomVelocity) {
        this.id = id;
        this.walls = Collections.unmodifiableList(walls);
        this.carrot = carrot;
        this.maxPlayers = Math.min(maxPlayers, horseSpawnpoints.size());
        this.horseSpawnpoints = Collections.unmodifiableList(horseSpawnpoints);
        this.imagePath = imagePath;
        this.horseSize = horseSize;
        this.initialRandomVelocity = initialRandomVelocity;
    }
}
