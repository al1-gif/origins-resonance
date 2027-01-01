package net.shuuphe.originsresonance.mixin;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.shuuphe.originsresonance.impl.LavaResistant;
import net.shuuphe.originsresonance.item.weapons.HellfireBook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class LavaSwimPoseMixin {
    @Inject(method = "updateSwimming", at = @At("HEAD"), cancellable = true)
    private void originsResonance$swimInLava(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (!HellfireBook.canSwimInLava(self) || !LavaResistant.isDeep(self)) return;

        boolean under = self.isSwimming() || self.isEyeInFluid(FluidTags.LAVA);
        self.setSwimming(under && self.isSprinting() && !self.isPassenger());
        ci.cancel();
    }

    @Inject(method = "isVisuallyCrawling", at = @At("HEAD"), cancellable = true)
    private void originsResonance$notCrawling(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (self.isInLava() && HellfireBook.canSwimInLava(self)) cir.setReturnValue(false);
    }
}