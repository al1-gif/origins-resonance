package net.shuuphe.originsresonance.impl;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.shuuphe.originsresonance.api.Indicator;
import net.shuuphe.originsresonance.api.Passive;
import net.shuuphe.originsresonance.api.PassiveState;
import net.shuuphe.originsresonance.api.SignatureWeapon;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PassiveDispatcher {
    private static final Map<UUID, Set<Passive>> ACTIVE = new HashMap<>();

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> server.getPlayerList().getPlayers()
                .forEach(PassiveDispatcher::tick));

        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damage, blocked) -> {
            if (blocked) return;
            if (source.getEntity() instanceof ServerPlayer player && player != entity) {
                passivesForAttack(player, source).forEach(passive -> passive.hit(player, entity, source));
            }
            if (entity instanceof ServerPlayer player) {
                updateActive(player).forEach(passive -> passive.hurt(player, source, damage));
            }
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (source.getEntity() instanceof ServerPlayer player && player != entity) {
                passivesForAttack(player, source).forEach(passive -> passive.kill(player, entity));
            }
            if (entity instanceof ServerPlayer player) forget(player);
        });

        UseItemCallback.EVENT.register((user, level, hand) -> {
            if (hand != InteractionHand.MAIN_HAND || user.isSpectator() || !(user instanceof ServerPlayer player)) {
                return InteractionResult.PASS;
            }
            for (Passive passive : updateActive(player)) {
                InteractionResult result = passive.use(player);
                if (result != InteractionResult.PASS) return result;
            }
            return InteractionResult.PASS;
        });

        ServerPlayConnectionEvents.DISCONNECT.register((listener, server) -> {
            forget(listener.player);
            IndicatorsPayload.forget(listener.player);
        });
    }

    private static void tick(ServerPlayer player) {
        Set<Passive> active = updateActive(player);
        active.forEach(passive -> passive.tick(player));

        List<Indicator> indicators = new ArrayList<>();
        active.forEach(passive -> passive.indicators(player, indicators));
        IndicatorsPayload.send(player, indicators);
    }

    private static Set<Passive> passivesForAttack(ServerPlayer player, DamageSource source) {
        if (source.getDirectEntity() instanceof AbstractArrow arrow && arrow.getWeaponItem() != null) {
            return passivesOf(player, arrow.getWeaponItem());
        }
        return updateActive(player);
    }

    private static Set<Passive> passivesOf(ServerPlayer player, ItemStack stack) {
        Set<Passive> passives = new LinkedHashSet<>();
        if (stack.getItem() instanceof SignatureWeapon weapon) {
            passives.addAll(weapon.universalPassives());
            if (weapon.isAttuned(player)) passives.addAll(weapon.signaturePassives());
        }
        return passives;
    }

    private static Set<Passive> updateActive(ServerPlayer player) {
        Set<Passive> next = player.isAlive() ? passivesOf(player, player.getMainHandItem()) : Set.of();

        Set<Passive> previous = ACTIVE.getOrDefault(player.getUUID(), Set.of());
        ACTIVE.put(player.getUUID(), next);
        previous.stream().filter(passive -> !next.contains(passive)).forEach(passive -> passive.unheld(player));
        next.stream().filter(passive -> !previous.contains(passive)).forEach(passive -> passive.held(player));
        return next;
    }

    private static void forget(ServerPlayer player) {
        Set<Passive> previous = ACTIVE.remove(player.getUUID());
        if (previous != null) previous.forEach(passive -> passive.unheld(player));
        PassiveState.clear(player);
    }

    public static double visibility(ServerPlayer player, Entity viewer) {
        return ACTIVE.getOrDefault(player.getUUID(), Set.of()).stream()
                .mapToDouble(passive -> passive.visibility(player, viewer))
                .reduce(1, (a, b) -> a * b);
    }
}