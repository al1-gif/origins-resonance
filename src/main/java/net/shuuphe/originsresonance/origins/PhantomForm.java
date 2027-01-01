package net.shuuphe.originsresonance.origins;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.shuuphe.originsresonance.impl.DissectorCombat;
import net.shuuphe.originsresonance.item.weapons.DissectorScythe;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PhantomForm {
    private static final int AMBUSH_WINDOW = 4 * 20;
    private static final Set<UUID> IN_FORM = new HashSet<>();
    private static final Map<UUID, Integer> AMBUSH_WINDOW_ENDS = new HashMap<>();
    private static final Set<UUID> NOTIFIED = new HashSet<>();
    private static Object power;
    private static Method isActive;

    public static void initialize() {
        if (!FabricLoader.getInstance().isModLoaded("origins-legacy")) return;
        try {
            Class<?> reference = Class.forName("io.github.apace100.apoli.power.PowerTypeReference");
            power = reference.getConstructor(Identifier.class)
                    .newInstance(Identifier.fromNamespaceAndPath("origins", "phantomize"));
            isActive = reference.getMethod("isActive", Entity.class);
        } catch (ReflectiveOperationException e) {
            LoggerFactory.getLogger("origins-resonance").warn("Could not find Phantom Form", e);
            return;
        }
        ServerTickEvents.END_SERVER_TICK.register(PhantomForm::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            IN_FORM.clear();
            AMBUSH_WINDOW_ENDS.clear();
            NOTIFIED.clear();
        });
    }

    public static boolean isActive(ServerPlayer player) {
        if (isActive == null) return false;
        try {
            return (boolean) isActive.invoke(power, player);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    public static boolean inAmbushWindow(ServerPlayer player) {
        Integer ends = AMBUSH_WINDOW_ENDS.get(player.getUUID());
        return ends != null && player.level().getServer().getTickCount() < ends;
    }

    public static void endAmbushWindow(ServerPlayer player) {
        AMBUSH_WINDOW_ENDS.remove(player.getUUID());
    }

    private static void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (isActive(player)) {
                IN_FORM.add(player.getUUID());
            } else if (IN_FORM.remove(player.getUUID()) && player.isAlive()) {
                AMBUSH_WINDOW_ENDS.put(player.getUUID(), server.getTickCount() + AMBUSH_WINDOW);
                NOTIFIED.remove(player.getUUID());
            }
            notifyAmbushReady(player);
        }
    }

    private static void notifyAmbushReady(ServerPlayer player) {
        if (!inAmbushWindow(player) || NOTIFIED.contains(player.getUUID())) return;
        if (DissectorCombat.incisionTarget(player) == null || !DissectorCombat.ambushReady(player)) return;
        if (!player.getInventory().contains(stack -> stack.getItem() instanceof DissectorScythe)) return;

        NOTIFIED.add(player.getUUID());
        player.connection.send(new ClientboundSetActionBarTextPacket(
                Component.translatable("message.origins-resonance.ambush_ready")));
    }
}