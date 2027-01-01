package net.shuuphe.originsresonance.client.impl;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.shuuphe.originsresonance.OriginsResonance;
import net.shuuphe.originsresonance.api.SignatureWeapon;
import net.shuuphe.originsresonance.impl.TransformPayload;
import net.shuuphe.originsresonance.item.weapons.DissectorScythe;
import net.shuuphe.originsresonance.item.weapons.HellfireBook;

// temp maybe
public final class Transform {
    public static void initialize() {
        KeyMapping key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.origins-resonance.transform",
                InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(),
                KeyMapping.Category.register(OriginsResonance.id("weapons"))));

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            // prioritizing transform when holding the book or the scythe
            if (key.same(client.options.keyPickItem)
                    && client.player.getMainHandItem().getItem() instanceof SignatureWeapon weapon
                    && (weapon instanceof HellfireBook || weapon instanceof DissectorScythe)
                    && weapon.isAttuned(client.player)) {
                while (client.options.keyPickItem.consumeClick()) {
                }
            }
            while (key.consumeClick()) ClientPlayNetworking.send(TransformPayload.INSTANCE);
        });
    }
}