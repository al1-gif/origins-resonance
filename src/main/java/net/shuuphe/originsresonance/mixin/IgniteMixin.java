package net.shuuphe.originsresonance.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.shuuphe.originsresonance.item.passives.HellfireFirePassive;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class IgniteMixin {
    @Inject(method = "igniteForTicks", at = @At("HEAD"))
    private void originsResonance$otherFire(int ticks, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) HellfireFirePassive.noteOtherFire(player, ticks);
    }
}