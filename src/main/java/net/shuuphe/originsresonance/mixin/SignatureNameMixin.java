package net.shuuphe.originsresonance.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.shuuphe.originsresonance.api.SignatureWeapon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public class SignatureNameMixin {
    // gold colorrred namee
    @ModifyReturnValue(method = "getHoverName", at = @At("RETURN"))
    private Component originsResonance$goldName(Component name) {
        return ((ItemStack) (Object) this).getItem() instanceof SignatureWeapon
                ? name.copy().withStyle(ChatFormatting.GOLD)
                : name;
    }
}