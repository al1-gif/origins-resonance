package net.shuuphe.originsresonance.api;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

/**
 * a weapon effect. override only the methods you need.
 * and runs only while the weapon is in the player's main hand.
 * <p>
 * one Passive object is shared by every player so keep per player data in a
 * {@link PassiveState} not in ordinary fields.
 * <p>
 */
public interface Passive {
    /**
     * the passive just became active.
     */
    default void held(ServerPlayer player) {
    }

    /**
     * swap, drop, death, logout or origin change.
     */
    default void unheld(ServerPlayer player) {
    }

    /**
     * every server tick while active.
     */
    default void tick(ServerPlayer player) {
    }

    /**
     * the player damaged an entity. includes projectiles and sweep attacks
     */
    default void hit(ServerPlayer player, LivingEntity target, DamageSource source) {
    }

    /**
     * the player took damage.
     */
    default void hurt(ServerPlayer player, DamageSource source, float amount) {
    }

    /**
     * the player killed an entity.
     */
    default void kill(ServerPlayer player, LivingEntity victim) {
    }

    /**
     * the player used (right clicked) with the weapon. return PASS to do nothing,
     * anything else stops later passives and the item's own use.
     */
    default InteractionResult use(ServerPlayer player) {
        return InteractionResult.PASS;
    }

    /**
     * adds indicators to show while active.
     */
    default void indicators(ServerPlayer player, List<Indicator> indicators) {
    }

    /**
     * multiplier on the range at which {@code viewer} detects the player.
     */
    default double visibility(ServerPlayer player, Entity viewer) {
        return 1;
    }
}