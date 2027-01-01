package net.shuuphe.originsresonance.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.LavaFogEnvironment;
import net.shuuphe.originsresonance.item.weapons.HellfireBook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LavaFogEnvironment.class)
public class LavaVisionMixin {
    // i might change this in future acc to my mood
    private static final float SIGHT = 48;

    @Inject(method = "setupFog", at = @At("TAIL"))
    private void originsResonance$seeInLava(CallbackInfo ci, @Local(argsOnly = true) FogData fog) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !(player.getMainHandItem().getItem() instanceof HellfireBook book)
                || !book.isAttuned(player)) return;

        fog.environmentalStart = -8;
        fog.environmentalEnd = SIGHT;
        fog.skyEnd = SIGHT;
        fog.cloudEnd = SIGHT;
    }
}