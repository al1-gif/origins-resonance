package net.shuuphe.originsresonance.impl;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;

public final class LavaResistant {
    public static boolean isShallow(Entity entity) {
        if (!entity.isInLava() || entity.isInWater()) return false;
        BlockPos pos = entity.blockPosition();
        return !entity.level().getFluidState(pos.below()).is(FluidTags.LAVA)
                && !entity.level().getFluidState(pos.above()).is(FluidTags.LAVA);
    }
}