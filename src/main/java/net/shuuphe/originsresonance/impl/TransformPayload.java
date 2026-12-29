package net.shuuphe.originsresonance.impl;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.shuuphe.originsresonance.OriginsResonance;
import net.shuuphe.originsresonance.item.weapons.HellfireBook;

public record TransformPayload() implements CustomPacketPayload {
    public static final TransformPayload INSTANCE = new TransformPayload();
    public static final Type<TransformPayload> TYPE = new Type<>(OriginsResonance.id("transform"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TransformPayload> CODEC = StreamCodec.unit(INSTANCE);

    public static void initialize() {
        PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) -> transform(context.player()));
    }

    // instant for now. animation not done yet. its in process.
    private static void transform(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (player.isSpectator() || !player.isAlive()
                || !(stack.getItem() instanceof HellfireBook book) || !book.isAttuned(player)) return;

        HellfireBook.setScythe(stack, !HellfireBook.isScythe(stack));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1, 1);
    }

    @Override
    public Type<TransformPayload> type() {
        return TYPE;
    }
}