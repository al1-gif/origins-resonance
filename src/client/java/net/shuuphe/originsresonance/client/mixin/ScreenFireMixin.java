package net.shuuphe.originsresonance.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.shuuphe.originsresonance.item.passives.HellfireFirePassive;
import net.shuuphe.originsresonance.item.weapons.HellfireBook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenFireMixin {
    // the first person flames on screen
    @Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
    private static void originsResonance$hideScreenFire(CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && player.getMainHandItem().getItem() instanceof HellfireBook book && book.isAttuned(player)
                && !HellfireFirePassive.isBurningFromElsewhere(player)) {
            ci.cancel();
        }
    }
}