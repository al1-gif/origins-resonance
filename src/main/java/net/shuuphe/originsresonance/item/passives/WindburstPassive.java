package net.shuuphe.originsresonance.item.passives;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SimpleExplosionDamageCalculator;
import net.minecraft.world.phys.Vec3;
import net.shuuphe.originsresonance.OriginsResonance;
import net.shuuphe.originsresonance.api.Indicator;
import net.shuuphe.originsresonance.api.Passive;
import net.shuuphe.originsresonance.api.PassiveState;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;

public class WindburstPassive implements Passive {
    private static final int MAX_STACKS = 4;
    private static final float DAMAGE_PER_STACK = 0.1f;
    private static final int KILL_WINDOW = 5 * 20;
    private static final float BURST_RADIUS = 1.2f;
    private static final float BURST_KNOCKBACK = 1.22f;

    private static final PassiveState<Integer> STACKS =
            PassiveState.saved(OriginsResonance.id("windburst_stacks"), Codec.INT);
    private final Map<UUID, PendingKill> pending = new HashMap<>();

    public WindburstPassive() {
        ServerLivingEntityEvents.AFTER_DEATH.register(this::died);
    }

    public boolean applyHit(ServerPlayer shooter, AbstractArrow arrow, LivingEntity target, Predicate<Float> damage) {
        int count = stacks(shooter);
        boolean windburst = arrow.isCritArrow();
        boolean spends = count >= MAX_STACKS || (!windburst && count > 0);

        long now = shooter.level().getGameTime();
        pending.values().removeIf(entry -> now > entry.expires());
        if (spends) {
            pending.remove(target.getUUID());
        } else if (windburst) {
            pending.put(target.getUUID(), new PendingKill(shooter.getUUID(), arrow.getUUID(), now + KILL_WINDOW));
        }

        boolean landed = damage.test(spends ? 1 + DAMAGE_PER_STACK * count : 1);
        if (!landed) {
            pending.remove(target.getUUID());
        } else if (spends) {
            STACKS.remove(shooter);
        }
        return landed;
    }

    public void burst(ServerLevel level, AbstractArrow arrow, Vec3 at) {
        ExplosionDamageCalculator wind = new SimpleExplosionDamageCalculator(true, false,
                Optional.of(BURST_KNOCKBACK),
                BuiltInRegistries.BLOCK.get(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map(Function.identity()));
        level.explode(arrow, null, wind, at.x, at.y, at.z, BURST_RADIUS, false, Level.ExplosionInteraction.TRIGGER,
                ParticleTypes.GUST_EMITTER_SMALL, ParticleTypes.GUST_EMITTER_LARGE, WeightedList.of(),
                SoundEvents.WIND_CHARGE_BURST);
    }

    private void died(LivingEntity victim, DamageSource source) {
        PendingKill entry = pending.remove(victim.getUUID());
        if (entry == null || victim.level().getGameTime() > entry.expires()) return;

        boolean byArrow = source.getDirectEntity() != null && source.getDirectEntity().getUUID().equals(entry.arrow());
        boolean byFall = source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypes.FELL_OUT_OF_WORLD);
        if (!byArrow && !byFall) return;

        ServerPlayer shooter = ((ServerLevel) victim.level()).getServer().getPlayerList().getPlayer(entry.shooter());
        if (shooter == null || !shooter.isAlive()) return;

        STACKS.set(shooter, Math.min(MAX_STACKS, stacks(shooter) + 1));
    }

    @Override
    public void indicators(ServerPlayer player, List<Indicator> indicators) {
        int count = stacks(player);
        if (count > 0) indicators.add(Indicator.stacks("indicator.origins-resonance.stacks", count, MAX_STACKS));
    }

    private int stacks(ServerPlayer player) {
        Integer count = STACKS.get(player);
        return count == null ? 0 : count;
    }

    private record PendingKill(UUID shooter, UUID arrow, long expires) {
    }
}