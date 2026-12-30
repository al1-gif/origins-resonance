package net.shuuphe.originsresonance.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.player.LocalPlayer;
import net.shuuphe.originsresonance.impl.LavaResistant;
import net.shuuphe.originsresonance.item.weapons.HellfireBook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public class LavaSwimInputMixin {
    // vanillas 2 water checks.
    @ModifyExpressionValue(method = {"shouldStopSwimSprinting", "aiStep"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isInWater()Z"))
    private boolean originsResonance$lavaIsWater(boolean inWater) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        return inWater || HellfireBook.canSwimInLava(self) && LavaResistant.isDeep(self);
    }
}