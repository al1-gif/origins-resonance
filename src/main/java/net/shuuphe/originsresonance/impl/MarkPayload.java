package net.shuuphe.originsresonance.impl;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.shuuphe.originsresonance.OriginsResonance;

public record MarkPayload(int entityId) implements CustomPacketPayload {
    public static final int NONE = -1;
    public static final Type<MarkPayload> TYPE = new Type<>(OriginsResonance.id("mark"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MarkPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, MarkPayload::entityId, MarkPayload::new);

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
    }

    @Override
    public Type<MarkPayload> type() {
        return TYPE;
    }
}