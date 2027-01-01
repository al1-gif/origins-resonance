package net.shuuphe.originsresonance.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.shuuphe.originsresonance.impl.PassiveDispatcher;
import net.shuuphe.originsresonance.impl.DissectorCombat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @SuppressWarnings("ConstantConditions")
    @Inject(method = "getVisibilityPercent", at = @At("RETURN"), cancellable = true)
    private void originsResonance$visibility(Entity viewer, CallbackInfoReturnable<Double> cir) {
        if (viewer != null && (Object) this instanceof ServerPlayer player) {
            cir.setReturnValue(cir.getReturnValueD() * PassiveDispatcher.visibility(player, viewer));
        }
    }

    @Inject(method = "heal", at = @At("HEAD"), cancellable = true)
    private void originsResonance$curse(float amount, CallbackInfo ci) {
        if (DissectorCombat.isCursed((LivingEntity) (Object) this)) ci.cancel();
    }
}