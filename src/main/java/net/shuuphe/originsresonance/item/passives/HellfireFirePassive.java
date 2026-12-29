package net.shuuphe.originsresonance.item.passives;

import net.minecraft.server.level.ServerPlayer;
import net.shuuphe.originsresonance.api.Passive;
import net.shuuphe.originsresonance.api.PassiveState;

public class HellfireFirePassive implements Passive {
    private static final int FIRE_TICKS = 100;
    private static final PassiveState<Long> OTHER_FIRE = new PassiveState<>();

    public static void noteOtherFire(ServerPlayer player, int ticks) {
        long until = player.level().getGameTime() + ticks;
        Long previous = OTHER_FIRE.get(player);
        if (previous == null || until > previous) OTHER_FIRE.set(player, until);
    }

    @Override
    public void tick(ServerPlayer player) {
        if (player.isInWaterOrRain() || player.isInPowderSnow) {
            OTHER_FIRE.remove(player);
            return;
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