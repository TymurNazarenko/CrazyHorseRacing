package de.thb.crazyhorseracing.controller;

import com.fasterxml.jackson.annotation.JsonView;
import de.thb.crazyhorseracing.entity.Admin;
import de.thb.crazyhorseracing.entity.Player;
import de.thb.crazyhorseracing.entity.response.MessageResponse;
import de.thb.crazyhorseracing.service.AdminManager;
import de.thb.crazyhorseracing.service.PlayerManager;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class PlayerManagementAPI {
    private final PlayerManager playerManager;
    private final AdminManager adminManager;

    public PlayerManagementAPI(PlayerManager playerManager, AdminManager adminManager) {
        this.playerManager = playerManager;
        this.adminManager = adminManager;
    }

    @GetMapping("/api/admin/players")
    @JsonView(Player.PlayerViews.AdminView.class)
    public ResponseEntity<List<Player>> getAllPlayers(HttpServletRequest request) {
        Admin admin = adminManager.getAdminByAdminAuthCookie(request);
        if (admin  == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(playerManager.getPlayers());
    }

    @GetMapping("/api/admin/players/{uuid}")
    @JsonView(Player.PlayerViews.AdminView.class)
    public ResponseEntity<Player> getPlayer(@PathVariable String uuid, HttpServletRequest request) {
        Admin admin = adminManager.getAdminByAdminAuthCookie(request);
        if (admin  == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(playerManager.getPlayerByUUID(uuid));
    }

    @PutMapping("/api/admin/players/{uuid}")
    @JsonView(Player.PlayerViews.AdminView.class)
    public ResponseEntity<Player> updatePlayer(@PathVariable String uuid, @RequestBody Player updatedFields, HttpServletRequest request) {
        Admin admin = adminManager.getAdminByAdminAuthCookie(request);
        if (admin  == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        Player playerToUpdate = playerManager.getPlayerByUUID(uuid);
        if (playerToUpdate == null) return ResponseEntity.notFound().build();

        playerManager.updatePlayer(playerToUpdate, updatedFields);
        return ResponseEntity.ok(playerToUpdate);
    }

    @DeleteMapping("/api/admin/players/{uuid}")
    @JsonView(Player.PlayerViews.AdminView.class)
    public ResponseEntity<Void> deletePlayer(@PathVariable String uuid, HttpServletRequest request) {
        Admin admin = adminManager.getAdminByAdminAuthCookie(request);
        if (admin  == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        Player toDelete = playerManager.getPlayerByUUID(uuid);
        if (toDelete == null) return ResponseEntity.notFound().build();

        playerManager.deletePlayer(toDelete);
        return ResponseEntity.noContent().build();
    }
}
