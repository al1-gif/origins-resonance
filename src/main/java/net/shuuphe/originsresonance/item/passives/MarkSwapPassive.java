package net.shuuphe.originsresonance.item.passives;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.shuuphe.originsresonance.api.Passive;
import net.shuuphe.originsresonance.api.PassiveState;
import net.shuuphe.originsresonance.impl.MarkPayload;

import java.util.UUID;

public class MarkSwapPassive implements Passive {
    private static final int MARK_TICKS = 60 * 20;
    private static final double SWAP_RANGE = 32;

    private final PassiveState<Mark> marks = new PassiveState<>();
    // entity id the wielder's client is currently outlining
    private final PassiveState<Integer> shown = new PassiveState<>();

    @Override
    public void tick(ServerPlayer player) {
        LivingEntity target = marked(player);
        int id = target == null ? MarkPayload.NONE : target.getId();
        Integer previous = shown.get(player);
        if (previous != null && previous == id) return;
        shown.set(player, id);
        ServerPlayNetworking.send(player, new MarkPayload(id));
    }

    @Override
    public void unheld(ServerPlayer player) {
        shown.remove(player);
        ServerPlayNetworking.send(player, new MarkPayload(MarkPayload.NONE));
    }

    @Override
    public void hit(ServerPlayer player, LivingEntity target, DamageSource source) {
        if (source.getDirectEntity() != player) return;
        marks.set(player, new Mark(target.getUUID(), player.level().getGameTime() + MARK_TICKS));
    }

    @Override
    public InteractionResult use(ServerPlayer player) {
        LivingEntity target = marked(player);
        if (target == null || player.distanceTo(target) > SWAP_RANGE) return InteractionResult.PASS;

        Vec3 from = player.position();
        Vec3 to = target.position();
        player.teleportTo(to.x, to.y, to.z);
        target.teleportTo(from.x, from.y, from.z);
        playTeleport(player, from);
        playTeleport(player, to);

        marks.remove(player);
        return InteractionResult.SUCCESS_SERVER;
    }

    private LivingEntity marked(ServerPlayer player) {
        Mark mark = marks.get(player);
        if (mark == null || player.level().getGameTime() > mark.expires()) return null;
        return player.level().getEntity(mark.target()) instanceof LivingEntity target && target.isAlive() ? target : null;
    }

    private static void playTeleport(ServerPlayer player, Vec3 at) {
        player.level().playSound(null, at.x, at.y, at.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1, 1);
    }

    private record Mark(UUID target, long expires) {
    }
}