package net.shuuphe.originsresonance.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FluidState;
import net.shuuphe.originsresonance.impl.LavaResistant;
import net.shuuphe.originsresonance.item.weapons.HellfireBook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LavaWalkMixin {
    private static final float LAVA_SPEED = 0.1f;

    @Inject(method = "shouldTravelInFluid", at = @At("HEAD"), cancellable = true)
    private void originsResonance$shallowLava(FluidState fluidState, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (HellfireBook.isHeldBy(self) && LavaResistant.isShallow(self)) cir.setReturnValue(false);
    }

    @ModifyArg(method = "travelInLava", index = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative(FLnet/minecraft/world/phys/Vec3;)V"))
    private float originsResonance$deepLava(float speed) {
        return HellfireBook.isHeldBy((LivingEntity) (Object) this) ? LAVA_SPEED : speed;
    }
}