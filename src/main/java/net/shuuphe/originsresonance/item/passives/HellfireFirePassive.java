package net.shuuphe.originsresonance.item.passives;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.shuuphe.originsresonance.OriginsResonance;
import net.shuuphe.originsresonance.api.Passive;
import net.shuuphe.originsresonance.api.PassiveState;

public class HellfireFirePassive implements Passive {
    private static final AttachmentType<Boolean> OTHER_BURNING = AttachmentRegistry.create(
            OriginsResonance.id("other_burning"),
            builder -> builder.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all()));
    private static final int FIRE_TICKS = 100;
    private static final PassiveState<Long> OTHER_FIRE = new PassiveState<>();

    public static void noteOtherFire(ServerPlayer player, int ticks) {
        long until = player.level().getGameTime() + ticks;
        Long previous = OTHER_FIRE.get(player);
        if (previous == null || until > previous) OTHER_FIRE.set(player, until);
    }

    public static boolean isBurningFromElsewhere(Entity entity) {
        return entity.hasAttached(OTHER_BURNING);
    }

    @Override
    public void tick(ServerPlayer player) {
        if (player.isInWaterOrRain() || player.isInPowderSnow) {
            OTHER_FIRE.remove(player);
            player.removeAttached(OTHER_BURNING);
            return;
        }
        Long until = OTHER_FIRE.get(player);
        boolean elsewhere = until != null && until > player.level().getGameTime();
        if (elsewhere != isBurningFromElsewhere(player)) {
            if (elsewhere) player.setAttached(OTHER_BURNING, true);
            else player.removeAttached(OTHER_BURNING);
        }

        if (!player.isSpectator() && player.getRemainingFireTicks() <= 1) player.setRemainingFireTicks(FIRE_TICKS);
    }

    @Override
    public void unheld(ServerPlayer player) {
        Long until = OTHER_FIRE.get(player);
        long left = until == null ? 0 : until - player.level().getGameTime();
        if (left > 0) player.setRemainingFireTicks((int) left);
        else player.clearFire();
    }
}