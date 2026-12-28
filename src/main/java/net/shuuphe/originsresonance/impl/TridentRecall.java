package net.shuuphe.originsresonance.impl;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.shuuphe.originsresonance.api.SignatureWeapon;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TridentRecall {
    private static final Map<UUID, Flight> FLIGHTS = new HashMap<>();
    private static final double SKIP_BEYOND = 128;
    private static final double SKIP_TO = 96;
    private static final double SPEED = 2.5;
    private static boolean hopping;

    private record Gate(ResourceKey<Level> from, Vec3 at, ResourceKey<Level> to, Vec3 arrival) {
    }

    private static final class Flight {
        ThrownTrident trident;
        final UUID owner;
        final Deque<Gate> route = new ArrayDeque<>();
        ResourceKey<Level> ownerLevel;
        Vec3 ownerPos;
        boolean returning;
        Vec3 fountain;

        Flight(ThrownTrident trident, ServerPlayer owner) {
            this.trident = trident;
            this.owner = owner.getUUID();
            this.ownerLevel = owner.level().dimension();
            this.ownerPos = owner.position();
        }
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(TridentRecall::check);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> FLIGHTS.clear());
    }

    public static boolean track(ThrownTrident trident, boolean returning) {
        Flight flight = FLIGHTS.get(trident.getUUID());
        if (flight == null) {
            if (!(trident.getOwner() instanceof ServerPlayer player)
                    || !(trident.getWeaponItem().getItem() instanceof SignatureWeapon weapon)
                    || !weapon.isAttuned(player)) return false;
            flight = new Flight(trident, player);
            FLIGHTS.put(trident.getUUID(), flight);
        }
        flight.trident = trident;
        flight.returning = returning;

        ServerPlayer owner = ((ServerLevel) trident.level()).getServer().getPlayerList().getPlayer(flight.owner);
        return returning && owner != null && owner.level() != trident.level();
    }

    public static boolean recalls(ThrownTrident trident) {
        return FLIGHTS.containsKey(trident.getUUID());
    }

    /**
     * for trident thrown to portal
     */
    public static void crossed(ThrownTrident trident, ResourceKey<Level> from, Vec3 leftAt) {
        Flight flight = FLIGHTS.get(trident.getUUID());
        if (hopping || flight == null) return;

        flight.trident = trident;
        if (from == Level.END && trident.level().dimension() == Level.OVERWORLD) {
            MinecraftServer server = ((ServerLevel) trident.level()).getServer();
            ServerPlayer owner = server.getPlayerList().getPlayer(flight.owner);
            if (owner == null) return;
            Vec3 spawn = spawnPoint(server, owner);
            trident.snapTo(spawn.x, spawn.y, spawn.z);
            trident.setDeltaMovement(Vec3.ZERO);
            trident.needsSync = true;
            keepLoaded(trident);
            return;
        }
        flight.route.addFirst(new Gate(trident.level().dimension(), trident.position(), from, leftAt));
    }

    private static void check(MinecraftServer server) {
        FLIGHTS.values().removeIf(flight -> {
            ThrownTrident trident = flight.trident;
            if (trident.isRemoved()) return true;

            ServerPlayer owner = server.getPlayerList().getPlayer(flight.owner);
            if (owner == null) return false;
            if (!owner.isAlive()) {
                keepLoaded(trident);
                return false;
            }
            noteOwner(flight, owner);

            if (owner.level() == trident.level()) {
                flight.route.clear();
                if (trident.isNoPhysics()) skipAhead(trident, owner.getEyePosition());
                keepLoaded(trident);
                return false;
            }

            if (trident.level().dimension() == Level.END) {
                leaveEnd(server, flight, owner);
            } else {
                Gate gate = flight.route.peekFirst();
                if (flight.returning && gate != null && gate.from() == trident.level().dimension()
                        && follow(server, flight, gate, gate.arrival())) {
                    flight.route.removeFirst();
                }
            }
            keepLoaded(flight.trident);
            return false;
        });
    }

    private static void leaveEnd(MinecraftServer server, Flight flight, ServerPlayer owner) {
        if (!flight.returning) return;
        ServerLevel end = (ServerLevel) flight.trident.level();
        if (server.getTickCount() % 20 == 0) flight.fountain = openFountain(end);
        if (flight.fountain == null) return;

        Gate exit = new Gate(Level.END, flight.fountain, Level.OVERWORLD, null);
        Vec3 toGate = flight.fountain.subtract(flight.trident.position());
        // spawnpoint is checked only once after it goes through
        Vec3 arrival = toGate.length() <= SPEED ? spawnPoint(server, owner) : null;
        if (follow(server, flight, exit, arrival)) {
            flight.route.stream().filter(gate -> gate.from() == Level.END).findFirst()
                    .ifPresent(flight.route::remove);
        }
    }

    private static Vec3 openFountain(ServerLevel end) {
        for (int y = 0; y < 200; y++) {
            if (end.getBlockState(new BlockPos(2, y, 0)).is(Blocks.END_PORTAL)) {
                return new Vec3(2.5, y + 1, 0.5);
            }
        }
        return null;
    }

    private static Vec3 spawnPoint(MinecraftServer server, ServerPlayer owner) {
        TeleportTransition respawn = owner.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING);
        if (respawn.newLevel().dimension() == Level.OVERWORLD) return respawn.position().add(0, 1, 0);
        return Vec3.atBottomCenterOf(server.overworld().getRespawnData().pos()).add(0, 1, 0);
    }

    // for case when owner leaves the dimension after throwning
    private static void noteOwner(Flight flight, ServerPlayer owner) {
        ResourceKey<Level> level = owner.level().dimension();
        if (level != flight.ownerLevel) {
            flight.route.addLast(new Gate(flight.ownerLevel, flight.ownerPos, level, owner.position()));
            flight.ownerLevel = level;
        }
        flight.ownerPos = owner.position();
    }

    private static boolean follow(MinecraftServer server, Flight flight, Gate gate, Vec3 arrival) {
        ThrownTrident trident = flight.trident;
        skipAhead(trident, gate.at());

        Vec3 toGate = gate.at().subtract(trident.position());
        if (toGate.length() > SPEED) {
            Vec3 next = trident.position().add(toGate.normalize().scale(SPEED));
            trident.snapTo(next.x, next.y, next.z);
            trident.needsSync = true;
            return false;
        }

        ServerLevel to = server.getLevel(gate.to());
        if (to == null || arrival == null) return false;

        hopping = true;
        Entity moved = trident.teleport(new TeleportTransition(to, arrival, Vec3.ZERO,
                trident.getYRot(), trident.getXRot(), TeleportTransition.DO_NOTHING));
        hopping = false;

        if (!(moved instanceof ThrownTrident next)) return false;
        flight.trident = next;
        return true;
    }

    private static void skipAhead(ThrownTrident trident, Vec3 target) {
        Vec3 away = trident.position().subtract(target);
        if (away.length() <= SKIP_BEYOND) return;

        Vec3 direction = away.normalize();
        Vec3 arrival = target.add(direction.scale(SKIP_TO));
        trident.snapTo(arrival.x, arrival.y, arrival.z);
        trident.setDeltaMovement(direction.scale(-SPEED));
        trident.needsSync = true;
    }

    private static void keepLoaded(ThrownTrident trident) {
        ServerLevel level = (ServerLevel) trident.level();
        level.resetEmptyTime();
        level.getChunkSource().addTicketWithRadius(TicketType.ENDER_PEARL, trident.chunkPosition(), 2);
    }
}