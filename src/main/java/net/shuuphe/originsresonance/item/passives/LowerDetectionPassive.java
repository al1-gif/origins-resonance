package net.shuuphe.originsresonance.item.passives;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.shuuphe.originsresonance.api.Passive;

public class LowerDetectionPassive implements Passive {
    private final EntityType<?> type;
    private final double multiplier;

    public LowerDetectionPassive(EntityType<?> type, double multiplier) {
        this.type = type;
        this.multiplier = multiplier;
    }

    @Override
    public double visibility(ServerPlayer player, Entity viewer) {
        return viewer.getType() == type ? multiplier : 1;
    }
}