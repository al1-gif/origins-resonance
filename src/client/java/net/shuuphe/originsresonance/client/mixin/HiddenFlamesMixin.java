package net.shuuphe.originsresonance.client.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.shuuphe.originsresonance.item.weapons.HellfireBook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class HiddenFlamesMixin {
    // flames on the model, for everyone looking at an attuned wielder
    @Inject(method = "displayFireAnimation", at = @At("HEAD"), cancellable = true)
    private void originsResonance$hideFlames(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof Player player && player.getMainHandItem().getItem() instanceof HellfireBook book
                && book.isAttuned(player)) {
            cir.setReturnValue(false);
        }
    }
}