package net.shuuphe.originsresonance.impl;

import net.fabricmc.fabric.api.item.v1.EnchantmentEvents;
import net.fabricmc.fabric.api.util.TriState;
import net.shuuphe.originsresonance.api.SignatureWeapon;

public final class EnchantmentRules {
    public static void initialize() {
        EnchantmentEvents.ALLOW_ENCHANTING.register((enchantment, target, context) ->
                target.getItem() instanceof SignatureWeapon weapon && weapon.rejects(enchantment) ? TriState.FALSE : TriState.DEFAULT);
    }
}