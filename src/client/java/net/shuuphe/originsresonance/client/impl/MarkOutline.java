package net.shuuphe.originsresonance.client.impl;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.shuuphe.originsresonance.impl.MarkPayload;
import net.shuuphe.originsresonance.item.weapons.DissectorScythe;

public final class MarkOutline {
    public static int color() {
        var player = Minecraft.getInstance().player;
        boolean scythe = player != null && player.getMainHandItem().getItem() instanceof DissectorScythe;
        return scythe ? 0xFFAAAAAA : 0xFF55FF55;
    }

    private static int entityId = MarkPayload.NONE;

    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(
                MarkPayload.TYPE, (payload, context) -> entityId = payload.entityId());
        ClientPlayConnectionEvents.DISCONNECT.register(
                (listener, client) -> entityId = MarkPayload.NONE);
    }

    public static boolean isMarked(int id) {
        return id == entityId;
    }
}