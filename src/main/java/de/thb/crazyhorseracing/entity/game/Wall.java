package de.thb.crazyhorseracing.entity.game;

public record Wall(Hitbox hitbox) implements AbsoluteHitboxObject {
    public Hitbox getAbsoluteHitbox() {
        return hitbox;
    }
}
