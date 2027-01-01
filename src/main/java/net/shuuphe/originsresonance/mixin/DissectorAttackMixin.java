package net.shuuphe.originsresonance.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.shuuphe.originsresonance.impl.DissectorCombat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class DissectorAttackMixin {
    @Inject(method = "attack", at = @At("HEAD"))
    private void originsResonance$beforeAttack(Entity target, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) DissectorCombat.beforeAttack(player, target);
    }

    @ModifyExpressionValue(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;canCriticalAttack(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean originsResonance$critical(boolean critical, Entity target) {
        if ((Object) this instanceof ServerPlayer player) DissectorCombat.checkAmbush(player, target, critical);
        return critical;
    }

    @ModifyArg(method = "attack", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private float originsResonance$ambushDamage(float damage) {
        return (Object) this instanceof ServerPlayer player ? DissectorCombat.ambushDamage(player, damage) : damage;
    }

    @ModifyExpressionValue(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean originsResonance$afterAttack(boolean hurt, Entity target) {
        if ((Object) this instanceof ServerPlayer player) DissectorCombat.afterAttack(player, target, hurt);
        return hurt;
    }
}