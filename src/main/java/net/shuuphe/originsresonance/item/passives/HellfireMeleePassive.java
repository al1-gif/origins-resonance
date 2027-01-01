package net.shuuphe.originsresonance.item.passives;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.shuuphe.originsresonance.api.Indicator;
import net.shuuphe.originsresonance.api.Passive;
import net.shuuphe.originsresonance.api.PassiveState;
import net.shuuphe.originsresonance.item.weapons.HellfireBook;

import java.util.List;
import java.util.UUID;

public class HellfireMeleePassive implements Passive {
    private static final int SLOW_TICKS = 3 * 20;
    private static final float FIRE_SECONDS = 4;
    private static final double SWEEP_RADIUS = 2;
    private static final float SWEEP_DAMAGE = 0.5f;

    private final PassiveState<Swing> swings = new PassiveState<>();

    public HellfireMeleePassive() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (player instanceof ServerPlayer attacker) {
                boolean sweeps = attacker.getAttackStrengthScale(0.5f) > 0.9f && attacker.onGround()
                        && !attacker.isSprinting();
                swings.set(attacker, new Swing(entity.getUUID(), level.getGameTime(), sweeps));
            }
            return InteractionResult.PASS;
        });
    }

    @Override
    public void hit(ServerPlayer player, LivingEntity target, DamageSource source) {
        if (source.getDirectEntity() == player) strike(player, target);
    }

    @Override
    public void indicators(ServerPlayer player, List<Indicator> indicators) {
        HellfireBook.fireballIndicator(player, indicators);
    }

    @Override
    public void kill(ServerPlayer player, LivingEntity victim) {
        strike(player, victim);
    }

    private void strike(ServerPlayer player, LivingEntity target) {
        Swing swing = swings.get(player);
        if (swing == null || !swing.target().equals(target.getUUID())
                || swing.time() != player.level().getGameTime()) return;
        swings.remove(player);

        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOW_TICKS, 0), player);
        if (!HellfireBook.isHellfireScythe(player.getMainHandItem())) return;

        target.igniteForSeconds(FIRE_SECONDS);
        if (swing.sweeps()) sweep(player, target);
    }

    private void sweep(ServerPlayer player, LivingEntity target) {
        ServerLevel level = (ServerLevel) player.level();
        float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * SWEEP_DAMAGE;

        for (LivingEntity near : level.getEntitiesOfClass(LivingEntity.class,
                target.getBoundingBox().inflate(SWEEP_RADIUS, 0.25, SWEEP_RADIUS))) {
            if (near == player || near == target || player.isAlliedTo(near)
                    || near instanceof ArmorStand stand && stand.isMarker()) continue;
            if (near.hurtServer(level, level.damageSources().playerAttack(player), damage)) {
                near.knockback(0.4, player.getX() - near.getX(), player.getZ() - near.getZ());
                near.igniteForSeconds(FIRE_SECONDS);
            }
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1, 1);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(0.5), target.getZ(),
                1, 0, 0, 0, 0);
    }

    private record Swing(UUID target, long time, boolean sweeps) {
    }
}