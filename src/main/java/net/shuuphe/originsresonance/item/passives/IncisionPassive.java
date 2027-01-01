package net.shuuphe.originsresonance.item.passives;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.shuuphe.originsresonance.api.Indicator;
import net.shuuphe.originsresonance.api.Passive;
import net.shuuphe.originsresonance.api.PassiveState;
import net.shuuphe.originsresonance.impl.MarkPayload;
import net.shuuphe.originsresonance.impl.Illusions;
import net.shuuphe.originsresonance.impl.DissectorCombat;
import net.shuuphe.originsresonance.item.weapons.DissectorScythe;

import java.util.List;

public class IncisionPassive implements Passive {
    private final PassiveState<Integer> shown = new PassiveState<>();

    @Override
    public void tick(ServerPlayer player) {
        LivingEntity target = DissectorCombat.incisionTarget(player);
        int id = target == null || target.level() != player.level() ? MarkPayload.NONE : target.getId();
        Integer previous = shown.get(player);
        if (previous != null && previous == id) return;
        shown.set(player, id);
        ServerPlayNetworking.send(player, new MarkPayload(id));
    }

    @Override
    public void indicators(ServerPlayer player, List<Indicator> indicators) {
        boolean attuned = player.getMainHandItem().getItem() instanceof DissectorScythe scythe
                && scythe.isAttuned(player);
        DissectorCombat.indicators(player, indicators, attuned);
        if (!attuned) return;
        Illusions.indicators(player, indicators);
    }

    @Override
    public void unheld(ServerPlayer player) {
        shown.remove(player);
        ServerPlayNetworking.send(player, new MarkPayload(MarkPayload.NONE));
    }
}