package net.shuuphe.originsresonance.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.shuuphe.originsresonance.impl.LavaResistant;
import net.shuuphe.originsresonance.item.weapons.HellfireBook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LavaWalkMixin {
    @Shadow
    protected void travelInWater(Vec3 input, double baseGravity, boolean isFalling, double oldY) {
    }

    // 1 tall lava works like air
    @Inject(method = "shouldTravelInFluid", at = @At("HEAD"), cancellable = true)
    private void originsResonance$shallowLava(FluidState fluidState, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (HellfireBook.isHeldBy(self) && LavaResistant.isShallow(self)) cir.setReturnValue(false);
    }

    // deeper lava moves exactly like water
    @Inject(method = "travelInLava", at = @At("HEAD"), cancellable = true)
    private void originsResonance$deepLava(Vec3 input, double baseGravity, boolean isFalling, double oldY, CallbackInfo ci) {
        if (!HellfireBook.canSwimInLava((LivingEntity) (Object) this)) return;
        travelInWater(input, baseGravity, isFalling, oldY);
        ci.cancel();
    }
}