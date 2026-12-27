package net.shuuphe.originsresonance.api;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.ApiStatus;

import java.util.function.BiPredicate;

/**
 * tells whether a player has an origin, on any origin layer.
 * zlways false without origins: legacy.
 */
public final class Attunement {
    private static BiPredicate<Player, Identifier> check = (player, origin) -> false;

    @ApiStatus.Internal
    public static void setCheck(BiPredicate<Player, Identifier> check) {
        Attunement.check = check;
    }

    public static boolean isAttuned(Player player, Identifier origin) {
        return check.test(player, origin);
    }
}