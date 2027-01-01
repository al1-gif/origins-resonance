package net.shuuphe.originsresonance.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.shuuphe.originsresonance.item.passives.EverburnPassive;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class ExternalFireMixin {
    @Inject(method = "igniteForTicks", at = @At("HEAD"))
    private void originsResonance$recordExternalFire(int ticks, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) EverburnPassive.recordExternalFire(player, ticks);
    }
}