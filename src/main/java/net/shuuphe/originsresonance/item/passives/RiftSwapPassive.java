package net.shuuphe.originsresonance.item.passives;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.shuuphe.originsresonance.OriginsResonance;
import net.shuuphe.originsresonance.api.Indicator;
import net.shuuphe.originsresonance.api.Passive;
import net.shuuphe.originsresonance.api.PassiveState;
import net.shuuphe.originsresonance.impl.MarkPayload;

import java.util.List;
import java.util.UUID;

public class RiftSwapPassive implements Passive {
    private static final int RIFT_TICKS = 60 * 20;
    private static final double SWAP_RANGE = 32;

    private static final PassiveState<Rift> RIFTS =
            PassiveState.saved(OriginsResonance.id("rift_mark"), Rift.CODEC);
    // entity id the wielders client is currently outlining
    private final PassiveState<Integer> shown = new PassiveState<>();

    @Override
    public void tick(ServerPlayer player) {
        LivingEntity target = riftTarget(player);
        int id = target == null ? MarkPayload.NONE : target.getId();
        Integer previous = shown.get(player);
        if (previous != null && previous == id) return;
        shown.set(player, id);
        ServerPlayNetworking.send(player, new MarkPayload(id));
    }

    @Override
    public void indicators(ServerPlayer player, List<Indicator> indicators) {
        if (riftTarget(player) == null) return;
        int left = (int) (RIFTS.get(player).expires() - player.level().getGameTime());
        if (left > 0) indicators.add(Indicator.timer("indicator.origins-resonance.rift_mark", left, RIFT_TICKS));
    }

    @Override
    public void unheld(ServerPlayer player) {
        shown.remove(player);
        ServerPlayNetworking.send(player, new MarkPayload(MarkPayload.NONE));
    }

    @Override
    public void hit(ServerPlayer player, LivingEntity target, DamageSource source) {
        if (source.getDirectEntity() != player) return;
        RIFTS.set(player, new Rift(target.getUUID(), player.level().getGameTime() + RIFT_TICKS));
    }

    @Override
    public InteractionResult use(ServerPlayer player) {
        LivingEntity target = riftTarget(player);
        if (target == null || player.distanceTo(target) > SWAP_RANGE) return InteractionResult.PASS;

        Vec3 from = player.position();
        Vec3 to = target.position();
        player.teleportTo(to.x, to.y, to.z);
        target.teleportTo(from.x, from.y, from.z);
        playTeleport(player, from);
        playTeleport(player, to);

        RIFTS.remove(player);
        return InteractionResult.SUCCESS_SERVER;
    }

    private LivingEntity riftTarget(ServerPlayer player) {
        Rift rift = RIFTS.get(player);
        if (rift == null || player.level().getGameTime() > rift.expires()) return null;
        return player.level().getEntity(rift.target()) instanceof LivingEntity target && target.isAlive() ? target : null;
    }

    private static void playTeleport(ServerPlayer player, Vec3 at) {
        player.level().playSound(null, at.x, at.y, at.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1, 1);
    }

    private record Rift(UUID target, long expires) {
        static final Codec<Rift> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("target").forGetter(Rift::target),
                Codec.LONG.fieldOf("expires").forGetter(Rift::expires)
        ).apply(instance, Rift::new));
    }
}