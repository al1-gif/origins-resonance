package net.shuuphe.originsresonance.api;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * per player data for a passive, kept when the weapon is put away. there are three kinds:
 * <ul>
 * <li>{@code new PassiveState<>()}: cleared on death and logout</li>
 * <li>{@link #saved}: survives logout and restarts, cleared on death. for stacks and marks</li>
 * <li>{@link #keptOnDeath}: survives all of them. for cooldowns, so they can't be skipped</li>
 * </ul>
 * make each one once. saved ones must be static and have their own id:
 * <pre>{@code
 * private static final PassiveState<Integer> STACKS =
 *         PassiveState.saved(Identifier.fromNamespaceAndPath("mymod", "stacks"), Codec.INT);
 * }</pre>
 * times should be stored as {@code level.getGameTime()}, the server tick count restarts at 0.
 */
public final class PassiveState<T> {
    private static final List<PassiveState<?>> ALL = new ArrayList<>();

    private final Map<UUID, T> values = new HashMap<>();

    private final AttachmentType<T> attachment;

    public PassiveState() {
        attachment = null;
        ALL.add(this);
    }

    private PassiveState(AttachmentType<T> attachment) {
        this.attachment = attachment;
    }

    public static <T> PassiveState<T> saved(Identifier id, Codec<T> codec) {
        return new PassiveState<>(AttachmentRegistry.<T>create(id, builder -> builder.persistent(codec)));
    }

    public static <T> PassiveState<T> keptOnDeath(Identifier id, Codec<T> codec) {
        return new PassiveState<>(AttachmentRegistry.<T>create(id,
                builder -> builder.persistent(codec).copyOnDeath()));
    }

    /**
     * the stored value or null if there is none.
     */
    public T get(ServerPlayer player) {
        return attachment == null ? values.get(player.getUUID()) : player.getAttached(attachment);
    }

    public void set(ServerPlayer player, T value) {
        if (attachment == null) values.put(player.getUUID(), value);
        else player.setAttached(attachment, value);
    }

    public void remove(ServerPlayer player) {
        if (attachment == null) values.remove(player.getUUID());
        else player.removeAttached(attachment);
    }

    @ApiStatus.Internal
    public static void clear(ServerPlayer player) {
        ALL.forEach(state -> state.remove(player));
    }
}