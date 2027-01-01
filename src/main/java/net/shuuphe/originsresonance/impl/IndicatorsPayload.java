package net.shuuphe.originsresonance.impl;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.shuuphe.originsresonance.OriginsResonance;
import net.shuuphe.originsresonance.api.Indicator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record IndicatorsPayload(List<Indicator> indicators) implements CustomPacketPayload {
    public static final Type<IndicatorsPayload> TYPE = new Type<>(OriginsResonance.id("indicators"));

    private static final StreamCodec<ByteBuf, Indicator> INDICATOR = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, Indicator::label,
            ByteBufCodecs.VAR_INT, indicator -> indicator.kind().ordinal(),
            ByteBufCodecs.VAR_INT, Indicator::value,
            ByteBufCodecs.VAR_INT, Indicator::max,
            (label, kind, value, max) -> new Indicator(label, Indicator.Kind.values()[kind], value, max));

    public static final StreamCodec<RegistryFriendlyByteBuf, IndicatorsPayload> CODEC =
            StreamCodec.composite(INDICATOR.apply(ByteBufCodecs.list()), IndicatorsPayload::indicators, IndicatorsPayload::new);

    private static final Map<UUID, List<Indicator>> SENT = new HashMap<>();

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> SENT.clear());
    }

    static void send(ServerPlayer player, List<Indicator> indicators) {
        if (indicators.equals(SENT.getOrDefault(player.getUUID(), List.of()))) return;
        SENT.put(player.getUUID(), indicators);
        ServerPlayNetworking.send(player, new IndicatorsPayload(indicators));
    }

    static void forget(ServerPlayer player) {
        SENT.remove(player.getUUID());
    }

    @Override
    public Type<IndicatorsPayload> type() {
        return TYPE;
    }
}