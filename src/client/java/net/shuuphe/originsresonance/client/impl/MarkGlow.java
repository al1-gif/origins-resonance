package net.shuuphe.originsresonance.client.impl;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.shuuphe.originsresonance.impl.MarkPayload;

public final class MarkGlow {
    public static final int COLOR = 0xFF55FF55;

    private static int entityId = MarkPayload.NONE;

    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(MarkPayload.TYPE, (payload, context) -> entityId = payload.entityId());
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> entityId = MarkPayload.NONE);
    }

    public static boolean isMarked(int id) {
        return id == entityId;
    }
}