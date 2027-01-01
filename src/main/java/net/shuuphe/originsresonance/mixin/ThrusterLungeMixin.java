package net.shuuphe.originsresonance.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.PiercingWeapon;
import net.shuuphe.originsresonance.item.weapons.Thruster;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PiercingWeapon.class)
public class ThrusterLungeMixin {
    @Inject(method = "attack", at = @At("TAIL"))
    private void originsResonance$lunge(LivingEntity attacker, EquipmentSlot hand, CallbackInfo ci) {
        if (attacker instanceof ServerPlayer player
                && player.getItemBySlot(hand).getItem() instanceof Thruster thruster) {
            thruster.lunge(player, hand);
        }
    }
}