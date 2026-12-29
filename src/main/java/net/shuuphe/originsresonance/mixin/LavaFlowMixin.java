package net.shuuphe.originsresonance.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.material.Fluid;
import net.shuuphe.originsresonance.impl.LavaResistant;
import net.shuuphe.originsresonance.item.weapons.HellfireBook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class LavaFlowMixin {
    // no push from flowing lava
    @WrapWithCondition(method = "updateFluidInteraction", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/EntityFluidInteraction;applyCurrentTo(Lnet/minecraft/tags/TagKey;Lnet/minecraft/world/entity/Entity;D)V"))
    private boolean originsResonance$lavaPush(EntityFluidInteraction interaction, TagKey<Fluid> fluid, Entity entity, double scale) {
        return !(fluid == FluidTags.LAVA && HellfireBook.isHeldBy(entity));
    }

    // lets a normal jump happen while standing in shallow lava
    @Inject(method = "getFluidJumpThreshold", at = @At("HEAD"), cancellable = true)
    private void originsResonance$lavaJump(CallbackInfoReturnable<Double> cir) {
        Entity self = (Entity) (Object) this;
        if (HellfireBook.isHeldBy(self) && LavaResistant.isShallow(self)) cir.setReturnValue(1.0);
    }
}