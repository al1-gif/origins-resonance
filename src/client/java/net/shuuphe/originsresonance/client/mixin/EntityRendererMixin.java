package net.shuuphe.originsresonance.client.mixin;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.shuuphe.originsresonance.client.impl.MarkOutline;
import net.shuuphe.originsresonance.entity.Illusion;
import net.shuuphe.originsresonance.impl.Illusions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void originsResonance$glow(Entity entity, EntityRenderState state, float partialTick, CallbackInfo ci) {
        // the illusions and the wielder look the same to everyone
        if (entity instanceof Illusion || entity.hasAttached(Illusions.VULNERABLE)) {
            state.outlineColor = Illusions.OUTLINE_COLOR;
        } else if (MarkOutline.isMarked(entity.getId())) {
            state.outlineColor = MarkOutline.color();
        }
    }
}