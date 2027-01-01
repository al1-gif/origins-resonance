package net.shuuphe.originsresonance.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.shuuphe.originsresonance.impl.TridentRecall;
import net.shuuphe.originsresonance.item.weapons.ConquerorTrident;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ThrownTrident.class)
public abstract class ThrownTridentMixin extends AbstractArrow {
    @Shadow
    private boolean dealtDamage;

    private ThrownTridentMixin(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }

    @Inject(method = "getLoyaltyFromItem", at = @At("HEAD"), cancellable = true)
    private void originsResonance$builtInLoyalty(ItemStack stack, CallbackInfoReturnable<Byte> cir) {
        if (stack.getItem() instanceof ConquerorTrident) cir.setReturnValue((byte) 3);
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void originsResonance$tick(CallbackInfo ci) {
        ThrownTrident trident = (ThrownTrident) (Object) this;
        if (trident.level().isClientSide() || !(trident.getWeaponItem().getItem() instanceof ConquerorTrident)) return;

        // on the way to another dimension tridentrecall moves it not vanilla
        if (TridentRecall.updateFlight(trident, dealtDamage)) {
            ci.cancel();
            return;
        }

        if (dealtDamage && TridentRecall.isTracked(trident) && trident.getOwner()
                instanceof ServerPlayer wielder && !wielder.isAlive()) {
            trident.setDeltaMovement(Vec3.ZERO);
            ci.cancel();
        }
    }

    // a new entity comes out the other side, note where the old one left from
    @Override
    public Entity teleport(TeleportTransition transition) {
        Level from = level();
        Vec3 leftAt = position();
        Entity moved = super.teleport(transition);
        if (moved instanceof ThrownTrident trident && moved.level() != from && !from.isClientSide()
                && trident.getWeaponItem().getItem() instanceof ConquerorTrident) {
            TridentRecall.crossed(trident, from.dimension(), leftAt);
        }
        return moved;
    }

    @Inject(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/projectile/arrow/AbstractArrow;tick()V"))
    private void originsResonance$flyStraightHome(CallbackInfo ci) {
        ThrownTrident trident = (ThrownTrident) (Object) this;
        if (level().isClientSide() || !(trident.getWeaponItem().getItem() instanceof ConquerorTrident)) return;
        if (!dealtDamage && !isNoPhysics()) return;
        if (!(trident.getOwner() instanceof ServerPlayer wielder) || !wielder.isAlive()) return;

        Vec3 toOwner = wielder.getEyePosition().subtract(position());
        double speed = Math.min(getDeltaMovement().length(), Math.min(2.5, toOwner.length()));
        setDeltaMovement(toOwner.normalize().scale(speed));
        needsSync = true;
    }

    @Override
    protected void onBelowWorld() {
        if (level().isClientSide()) return;

        ThrownTrident trident = (ThrownTrident) (Object) this;
        if (!TridentRecall.isTracked(trident)) {
            super.onBelowWorld();
            return;
        }

        if (trident.getOwner() instanceof ServerPlayer wielder && wielder.isAlive()) {
            if (!dealtDamage) {
                setDeltaMovement(getDeltaMovement().scale(0.2));
                dealtDamage = true;
            }
        } else {
            setDeltaMovement(Vec3.ZERO);
        }
    }

    @ModifyArg(method = "onHitEntity", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private float originsResonance$stackedThrow(float damage) {
        ThrownTrident trident = (ThrownTrident) (Object) this;
        if (trident.getOwner() instanceof ServerPlayer player
                && trident.getWeaponItem().getItem() instanceof ConquerorTrident weapon) {
            return damage * weapon.thrownDamageMultiplier(player);
        }
        return damage;
    }
}