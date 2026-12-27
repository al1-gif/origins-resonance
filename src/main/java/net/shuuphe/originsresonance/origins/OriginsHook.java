package net.shuuphe.originsresonance.origins;

import io.github.apace100.origins.registry.ModComponents;
import net.shuuphe.originsresonance.api.Attunement;

public final class OriginsHook {
    public static void initialize() {
        Attunement.setCheck((player, origin) -> ModComponents.ORIGIN.get(player).getOrigins().values().stream()
                .anyMatch(chosen -> chosen.getIdentifier().equals(origin)));
    }
}