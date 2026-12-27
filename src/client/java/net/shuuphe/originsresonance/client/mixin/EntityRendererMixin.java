package net.shuuphe.originsresonance.client.mixin;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.shuuphe.originsresonance.client.impl.MarkGlow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void originsResonance$markGlow(Entity entity, EntityRenderState state, float partialTick, CallbackInfo ci) {
        if (MarkGlow.isMarked(entity.getId())) state.outlineColor = MarkGlow.COLOR;
    }
}