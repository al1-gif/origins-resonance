package net.shuuphe.originsresonance.item.weapons;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.shuuphe.originsresonance.OriginsResonance;

public class HellfireFireball extends LargeFireball {
    private static final int POWER = 1;
    private static final int SLOW_TICKS = 3 * 20;
    private static final ResourceKey<DamageType> BLAST =
            ResourceKey.create(Registries.DAMAGE_TYPE, OriginsResonance.id("hellfire_blast"));

    public HellfireFireball(ServerLevel level, ServerPlayer owner, Vec3 direction) {
        super(level, owner, direction, POWER);
    }

    @Override
    protected void onHit(HitResult hit) {
        if (!(level() instanceof ServerLevel level)) return;

        if (hit instanceof EntityHitResult entityHit) onHitEntity(entityHit);
        else if (hit instanceof BlockHitResult blockHit) onHitBlock(blockHit);

        DamageSource blast = new DamageSource(
                level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(BLAST), this, getOwner());
        level.explode(this, blast, null, getX(), getY(), getZ(), POWER,
                level.getGameRules().get(GameRules.MOB_GRIEFING), Level.ExplosionInteraction.MOB);
        discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (hit.getEntity() instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOW_TICKS, 0), getOwner());
        }
    }
}