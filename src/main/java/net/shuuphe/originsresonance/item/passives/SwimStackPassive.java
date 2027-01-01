package net.shuuphe.originsresonance.item.passives;

import com.mojang.serialization.Codec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.shuuphe.originsresonance.OriginsResonance;
import net.shuuphe.originsresonance.api.Indicator;
import net.shuuphe.originsresonance.api.Passive;
import net.shuuphe.originsresonance.api.PassiveState;

import java.util.List;

public class SwimStackPassive implements Passive {
    private static final int TICKS_PER_STACK = 5 * 20;
    private static final int MAX_STACKS = 5;
    private static final double DAMAGE_PER_STACK = 0.06;
    private static final double KNOCKBACK_PER_STACK = 0.04;
    private static final double BASE_KNOCKBACK = 0.4;

    private static final PassiveState<Integer> STACKS =
            PassiveState.saved(OriginsResonance.id("swim_stacks"), Codec.INT);
    private final PassiveState<Integer> swimTicks = new PassiveState<>();

    public float damageMultiplier(ServerPlayer player) {
        return (float) (1 + DAMAGE_PER_STACK * stacks(player));
    }

    @Override
    public void tick(ServerPlayer player) {
        buildStack(player);
        updateDamageBonus(player);
    }

    @Override
    public void indicators(ServerPlayer player, List<Indicator> indicators) {
        int count = stacks(player);
        if (count > 0) indicators.add(Indicator.stacks("indicator.origins-resonance.stacks", count, MAX_STACKS));

        Integer ticks = swimTicks.get(player);
        if (ticks != null) {
            indicators.add(Indicator.cooldown("indicator.origins-resonance.next_stack", TICKS_PER_STACK - ticks, TICKS_PER_STACK));
        }
    }

    @Override
    public void unheld(ServerPlayer player) {
        swimTicks.remove(player);
        AttributeInstance damage = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) damage.removeModifier(OriginsResonance.id("swim_stack_damage"));
    }

    @Override
    public void hit(ServerPlayer player, LivingEntity target, DamageSource source) {
        int count = stacks(player);
        if (count == 0) return;

        Vec3 away = target.position().subtract(player.position()).multiply(1, 0, 1).normalize();
        double resisted = Math.max(0, 1 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        double strength = BASE_KNOCKBACK * KNOCKBACK_PER_STACK * count * resisted;
        target.push(away.x * strength, 0, away.z * strength);
        target.hurtMarked = true;

        STACKS.remove(player);
    }

    @Override
    public void kill(ServerPlayer player, LivingEntity victim) {
        STACKS.remove(player);
    }

    private void buildStack(ServerPlayer player) {
        boolean natural = !player.hasEffect(MobEffects.WATER_BREATHING)
                && player.getAirSupply() >= player.getMaxAirSupply();
        if (!player.isSwimming() || !natural || stacks(player) >= MAX_STACKS) {
            swimTicks.remove(player);
            return;
        }

        Integer previous = swimTicks.get(player);
        int ticks = previous == null ? 1 : previous + 1;
        if (ticks < TICKS_PER_STACK) {
            swimTicks.set(player, ticks);
            return;
        }

        swimTicks.remove(player);
        STACKS.set(player, stacks(player) + 1);
    }

    private void updateDamageBonus(ServerPlayer player) {
        AttributeInstance damage = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage == null) return;

        double bonus = DAMAGE_PER_STACK * stacks(player);
        AttributeModifier current = damage.getModifier(OriginsResonance.id("swim_stack_damage"));
        if (bonus == 0) {
            if (current != null) damage.removeModifier(current.id());
        } else if (current == null || current.amount() != bonus) {
            damage.addOrUpdateTransientModifier(new AttributeModifier(OriginsResonance.id("swim_stack_damage"),
                    bonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    private int stacks(ServerPlayer player) {
        Integer count = STACKS.get(player);
        return count == null ? 0 : count;
    }
}