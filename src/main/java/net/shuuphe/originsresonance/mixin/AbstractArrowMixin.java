package net.shuuphe.originsresonance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.shuuphe.originsresonance.item.weapons.FeatherBow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public class AbstractArrowMixin {
    @WrapOperation(method = "onHitEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean originsResonance$windburstHit(Entity target, DamageSource source, float damage,
                                                  Operation<Boolean> original, @Local(argsOnly = true) EntityHitResult hit) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;
        FeatherBow bow = originsResonance$bow(arrow);
        if (bow == null) return original.call(target, source, damage);

        ServerPlayer shooter = (ServerPlayer) arrow.getOwner();
        boolean windburst = arrow.isCritArrow();
        boolean landed = target instanceof LivingEntity living
                ? bow.windburst().applyHit(shooter, arrow, living, multiplier -> original.call(target, source, damage * multiplier))
                : original.call(target, source, damage);

        if (windburst) {
            bow.windburst().burst((ServerLevel) arrow.level(), arrow, hit.getLocation());
            arrow.setCritArrow(false);
        }
        return landed;
    }

    @Inject(method = "onHitBlock", at = @At("HEAD"))
    private void originsResonance$windburstBlock(BlockHitResult hit, CallbackInfo ci) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;
        FeatherBow bow = originsResonance$bow(arrow);
        if (bow == null || !arrow.isCritArrow()) return;

        Vec3 at = hit.getLocation().add(hit.getDirection().getUnitVec3().scale(0.25));
        bow.windburst().burst((ServerLevel) arrow.level(), arrow, at);
        arrow.setCritArrow(false);
    }

    private static FeatherBow originsResonance$bow(AbstractArrow arrow) {
        if (arrow.level().isClientSide() || !(arrow.getOwner() instanceof ServerPlayer player)) return null;
        ItemStack weapon = arrow.getWeaponItem();
        return weapon != null && weapon.getItem() instanceof FeatherBow bow && bow.isAttuned(player) ? bow : null;
    }
}