package net.shuuphe.originsresonance.item.passives;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.shuuphe.originsresonance.OriginsResonance;
import net.shuuphe.originsresonance.api.Passive;
import net.shuuphe.originsresonance.api.PassiveState;

public class EverburnPassive implements Passive {
    private static final AttachmentType<Boolean> ON_EXTERNAL_FIRE = AttachmentRegistry.create(
            OriginsResonance.id("on_external_fire"),
            builder -> builder.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all()));
    private static final int EVERBURN_TICKS = 100;
    private static final PassiveState<Long> EXTERNAL_FIRE =
            PassiveState.saved(OriginsResonance.id("external_fire_until"), Codec.LONG);

    public static void recordExternalFire(ServerPlayer player, int ticks) {
        long until = player.level().getGameTime() + ticks;
        Long previous = EXTERNAL_FIRE.get(player);
        if (previous == null || until > previous) EXTERNAL_FIRE.set(player, until);
    }

    public static boolean isOnExternalFire(Entity entity) {
        return entity.hasAttached(ON_EXTERNAL_FIRE);
    }

    @Override
    public void tick(ServerPlayer player) {
        if (player.isInWaterOrRain() || player.isInPowderSnow) {
            EXTERNAL_FIRE.remove(player);
            player.removeAttached(ON_EXTERNAL_FIRE);
            return;
        }
        Long until = EXTERNAL_FIRE.get(player);
        boolean external = until != null && until > player.level().getGameTime();
        if (external != isOnExternalFire(player)) {
            if (external) player.setAttached(ON_EXTERNAL_FIRE, true);
            else player.removeAttached(ON_EXTERNAL_FIRE);
        }

        if (!player.isSpectator() && player.getRemainingFireTicks() <= 1) player.setRemainingFireTicks(EVERBURN_TICKS);
    }

    @Override
    public void unheld(ServerPlayer player) {
        Long until = EXTERNAL_FIRE.get(player);
        long left = until == null ? 0 : until - player.level().getGameTime();
        if (left > 0) player.setRemainingFireTicks((int) left);
        else player.clearFire();
    }
}