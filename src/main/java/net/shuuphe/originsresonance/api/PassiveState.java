package net.shuuphe.originsresonance.api;

import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * per player data for a passive. cleared on death and logout, kept when the weapon is put away.
 * not saved to disk. make each one once, as a field of your passive.
 * <pre>{@code
 * private final PassiveState<Integer> stacks = new PassiveState<>();
 * }</pre>
 */
public final class PassiveState<T> {
    private static final List<PassiveState<?>> ALL = new ArrayList<>();

    private final Map<UUID, T> values = new HashMap<>();

    public PassiveState() {
        ALL.add(this);
    }

    /**
     * the stored value or null if there is none.
     */
    public T get(ServerPlayer player) {
        return values.get(player.getUUID());
    }

    public void set(ServerPlayer player, T value) {
        values.put(player.getUUID(), value);
    }

    public void remove(ServerPlayer player) {
        values.remove(player.getUUID());
    }

    @ApiStatus.Internal
    public static void clear(ServerPlayer player) {
        ALL.forEach(state -> state.remove(player));
    }
}