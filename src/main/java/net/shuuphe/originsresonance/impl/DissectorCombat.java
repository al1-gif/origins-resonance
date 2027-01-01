package net.shuuphe.originsresonance.impl;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.shuuphe.originsresonance.OriginsResonance;
import net.shuuphe.originsresonance.api.Indicator;
import net.shuuphe.originsresonance.api.PassiveState;
import net.shuuphe.originsresonance.item.weapons.DissectorScythe;
import net.shuuphe.originsresonance.origins.PhantomForm;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class DissectorCombat {
    private static final int INCISION_SEEN = 6 * 20;
    private static final int INCISION_UNSEEN = 10 * 20;
    private static final int INCISION_COOLDOWN = 5 * 20;
    private static final int CURSE = 3 * 20;
    private static final int AMBUSH_COOLDOWN = 120 * 20;
    private static final float AMBUSH_DAMAGE = 1.4f;
    private static final int HEAL_COOLDOWN = 5 * 20;

    private static final AttachmentType<Long> AMBUSH_READY = AttachmentRegistry.create(
            OriginsResonance.id("ambush_ready"),
            builder -> builder.persistent(Codec.LONG).copyOnDeath());
    private static final PassiveState<Long> INCISION_READY =
            PassiveState.keptOnDeath(OriginsResonance.id("incision_ready"), Codec.LONG);
    private static final PassiveState<Long> HEAL_READY =
            PassiveState.keptOnDeath(OriginsResonance.id("heal_ready"), Codec.LONG);
    private static final PassiveState<Incision> INCISION =
            PassiveState.keptOnDeath(OriginsResonance.id("incision"), Incision.CODEC);

    private static final Map<UUID, AttackState> ATTACK_STATES = new HashMap<>();
    private static final Map<UUID, Integer> CURSED = new HashMap<>();

    private static final class AttackState {
        boolean unseen;
        boolean ambush;
    }

    private record Incision(UUID target, long ends) {
        static final Codec<Incision> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("target").forGetter(Incision::target),
                Codec.LONG.fieldOf("ends").forGetter(Incision::ends)
        ).apply(instance, Incision::new));
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(DissectorCombat::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            ATTACK_STATES.clear();
            CURSED.clear();
        });
    }

    public static LivingEntity incisionTarget(ServerPlayer player) {
        Incision incision = activeIncision(player);
        if (incision == null) return null;
        return player.level().getEntity(incision.target()) instanceof LivingEntity target && target.isAlive()
                ? target : null;
    }

    public static boolean ambushReady(ServerPlayer player) {
        return ambushLeft(player) <= 0;
    }

    public static void indicators(ServerPlayer player, List<Indicator> indicators, boolean attuned) {
        long incisionLeft = left(INCISION_READY, player);
        if (activeIncision(player) == null && incisionLeft > 0) {
            indicators.add(Indicator.cooldown("indicator.origins-resonance.incision_cooldown",
                    (int) Math.min(incisionLeft, INCISION_COOLDOWN), INCISION_COOLDOWN));
        }

        long ambush = ambushLeft(player);
        if (attuned && ambush > 0) {
            indicators.add(Indicator.cooldown("indicator.origins-resonance.ambush", (int) ambush, AMBUSH_COOLDOWN));
        }
    }

    public static void beforeAttack(ServerPlayer player, Entity target) {
        if (scythe(player) == null) return;
        AttackState state = ATTACK_STATES.computeIfAbsent(player.getUUID(), id -> new AttackState());
        state.ambush = false;
        state.unseen = target instanceof LivingEntity living && unseen(player, living);
    }

    public static void checkAmbush(ServerPlayer player, Entity target, boolean critical) {
        DissectorScythe weapon = scythe(player);
        AttackState state = ATTACK_STATES.get(player.getUUID());
        if (!critical || weapon == null || state == null || !weapon.isAttuned(player)) return;

        state.ambush = incisionTarget(player) == target
                && ambushReady(player)
                && PhantomForm.inAmbushWindow(player);
    }

    public static float ambushDamage(ServerPlayer player, float damage) {
        AttackState state = ATTACK_STATES.get(player.getUUID());
        return state != null && state.ambush && scythe(player) != null ? damage * AMBUSH_DAMAGE : damage;
    }

    public static void afterAttack(ServerPlayer player, Entity target, boolean hurt) {
        DissectorScythe weapon = scythe(player);
        AttackState state = ATTACK_STATES.get(player.getUUID());
        if (!hurt || weapon == null || state == null || !(target instanceof LivingEntity living)) return;

        int now = now(player);
        if (state.ambush) {
            state.ambush = false;
            player.setAttached(AMBUSH_READY, player.level().getGameTime() + AMBUSH_COOLDOWN);
            PhantomForm.endAmbushWindow(player);
        } else if (left(INCISION_READY, player) <= 0 && living.isAlive()) {
            int duration = state.unseen ? INCISION_UNSEEN : INCISION_SEEN;
            INCISION.set(player, new Incision(living.getUUID(), player.level().getGameTime() + duration));
            INCISION_READY.set(player, player.level().getGameTime() + duration + INCISION_COOLDOWN);
            if (state.unseen) CURSED.put(living.getUUID(), now + CURSE);
        }

        if (weapon.isAttuned(player) && left(HEAL_READY, player) <= 0 && player.getHealth() < player.getMaxHealth()) {
            player.heal(2);
            HEAL_READY.set(player, player.level().getGameTime() + HEAL_COOLDOWN);
        }
    }

    public static boolean isCursed(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel level)) return false;
        Integer until = CURSED.get(entity.getUUID());
        return until != null && level.getServer().getTickCount() < until;
    }

    private static void tick(MinecraftServer server) {
        int now = server.getTickCount();
        server.getPlayerList().getPlayers().forEach(player -> endIncisionIfDead(server, player));
        CURSED.values().removeIf(until -> now >= until);
    }

    private static void endIncisionIfDead(MinecraftServer server, ServerPlayer player) {
        Incision incision = activeIncision(player);
        if (incision == null) return;

        for (ServerLevel level : server.getAllLevels()) {
            if (level.getEntity(incision.target()) instanceof LivingEntity target && !target.isAlive()) {
                INCISION.remove(player);
                INCISION_READY.set(player, player.level().getGameTime() + INCISION_COOLDOWN);
                return;
            }
        }
    }

    private static Incision activeIncision(ServerPlayer player) {
        Incision incision = INCISION.get(player);
        return incision != null && player.level().getGameTime() < incision.ends() ? incision : null;
    }

    private static boolean unseen(ServerPlayer player, LivingEntity target) {
        if (target instanceof Mob mob && mob.getTarget() == player) return false;
        if (player.isInvisible() || PhantomForm.isActive(player)) return true;

        Vec3 toPlayer = player.getEyePosition().subtract(target.getEyePosition()).normalize();
        return target.getViewVector(1).dot(toPlayer) < 0.5 || !target.hasLineOfSight(player);
    }

    private static DissectorScythe scythe(ServerPlayer player) {
        return player.getMainHandItem().getItem() instanceof DissectorScythe scythe ? scythe : null;
    }

    private static long left(PassiveState<Long> readyAt, ServerPlayer player) {
        Long ready = readyAt.get(player);
        return ready == null ? 0 : ready - player.level().getGameTime();
    }

    private static long ambushLeft(ServerPlayer player) {
        return player.getAttachedOrElse(AMBUSH_READY, 0L) - player.level().getGameTime();
    }

    private static int now(ServerPlayer player) {
        return player.level().getServer().getTickCount();
    }
}