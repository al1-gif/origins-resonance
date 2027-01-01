package net.shuuphe.originsresonance.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.shuuphe.originsresonance.impl.Illusions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// illusions outilne only wat they wear and hold jus like phantom
@Mixin(value = LivingEntityRenderer.class, priority = 1500)
public class IllusionOutlineMixin {
    @ModifyExpressionValue(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;appearsGlowing()Z"))
    private boolean originsResonance$noBodyOutline(boolean glowing, @Local(argsOnly = true) LivingEntityRenderState state) {
        return glowing && !(state.isInvisible && state.outlineColor == Illusions.OUTLINE_COLOR);
    }
}