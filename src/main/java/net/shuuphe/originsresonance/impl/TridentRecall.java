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
    private static boolean teleporting;
    private record Portal(ResourceKey<Level> from, Vec3 at, ResourceKey<Level> to, Vec3 arrival) {
    }

    private static final class Flight {
        ThrownTrident trident;
        final UUID wielder;
        final Deque<Portal> route = new ArrayDeque<>();
        ResourceKey<Level> wielderLevel;
        Vec3 wielderPos;
        boolean returning;
        Vec3 exitPortal;

        Flight(ThrownTrident trident, ServerPlayer wielder) {
            this.trident = trident;
            this.wielder = wielder.getUUID();
            this.wielderLevel = wielder.level().dimension();
            this.wielderPos = wielder.position();
        }
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(TridentRecall::check);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> FLIGHTS.clear());
    }

    public static boolean updateFlight(ThrownTrident trident, boolean returning) {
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

        ServerPlayer wielder = ((ServerLevel) trident.level()).getServer().getPlayerList().getPlayer(flight.wielder);
        return returning && wielder != null && wielder.level() != trident.level();
    }

    public static boolean isTracked(ThrownTrident trident) {
        return FLIGHTS.containsKey(trident.getUUID());
    }

    /**
     * for trident thrown to portal
     */
    public static void crossed(ThrownTrident trident, ResourceKey<Level> from, Vec3 leftAt) {
        Flight flight = FLIGHTS.get(trident.getUUID());
        if (teleporting || flight == null) return;

        flight.trident = trident;
        if (from == Level.END && trident.level().dimension() == Level.OVERWORLD) {
            MinecraftServer server = ((ServerLevel) trident.level()).getServer();
            ServerPlayer wielder = server.getPlayerList().getPlayer(flight.wielder);
            if (wielder == null) return;
            Vec3 spawn = spawnPoint(server, wielder);
            trident.snapTo(spawn.x, spawn.y, spawn.z);
            trident.setDeltaMovement(Vec3.ZERO);
            trident.needsSync = true;
            keepLoaded(trident);
            return;
        }
        flight.route.addFirst(new Portal(trident.level().dimension(), trident.position(), from, leftAt));
    }

    private static void check(MinecraftServer server) {
        FLIGHTS.values().removeIf(flight -> {
            ThrownTrident trident = flight.trident;
            if (trident.isRemoved()) return true;

            ServerPlayer wielder = server.getPlayerList().getPlayer(flight.wielder);
            if (wielder == null) return false;
            if (!wielder.isAlive()) {
                keepLoaded(trident);
                return false;
            }
            trackWielder(flight, wielder);

            if (wielder.level() == trident.level()) {
                flight.route.clear();
                if (trident.isNoPhysics()) skipAhead(trident, wielder.getEyePosition());
                keepLoaded(trident);
                return false;
            }

            if (trident.level().dimension() == Level.END) {
                leaveEnd(server, flight, wielder);
            } else {
                Portal portal = flight.route.peekFirst();
                if (flight.returning && portal != null && portal.from() == trident.level().dimension()
                        && follow(server, flight, portal, portal.arrival())) {
                    flight.route.removeFirst();
                }
            }
            keepLoaded(flight.trident);
            return false;
        });
    }

    private static void leaveEnd(MinecraftServer server, Flight flight, ServerPlayer wielder) {
        if (!flight.returning) return;
        ServerLevel end = (ServerLevel) flight.trident.level();
        if (server.getTickCount() % 20 == 0) flight.exitPortal = findExitPortal(end);
        if (flight.exitPortal == null) return;

        Portal exit = new Portal(Level.END, flight.exitPortal, Level.OVERWORLD, null);
        Vec3 toPortal = flight.exitPortal.subtract(flight.trident.position());
        // spawnpoint is checked only once after it goes through
        Vec3 arrival = toPortal.length() <= SPEED ? spawnPoint(server, wielder) : null;
        if (follow(server, flight, exit, arrival)) {
            flight.route.stream().filter(portal -> portal.from() == Level.END).findFirst()
                    .ifPresent(flight.route::remove);
        }
    }

    private static Vec3 findExitPortal(ServerLevel end) {
        for (int y = 0; y < 200; y++) {
            if (end.getBlockState(new BlockPos(2, y, 0)).is(Blocks.END_PORTAL)) {
                return new Vec3(2.5, y + 1, 0.5);
            }
        }
        return null;
    }

    private static Vec3 spawnPoint(MinecraftServer server, ServerPlayer wielder) {
        TeleportTransition respawn = wielder.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING);
        if (respawn.newLevel().dimension() == Level.OVERWORLD) return respawn.position().add(0, 1, 0);
        return Vec3.atBottomCenterOf(server.overworld().getRespawnData().pos()).add(0, 1, 0);
    }

    // for case when wielder leaves the dimension after throwning
    private static void trackWielder(Flight flight, ServerPlayer wielder) {
        ResourceKey<Level> level = wielder.level().dimension();
        if (level != flight.wielderLevel) {
            flight.route.addLast(new Portal(flight.wielderLevel, flight.wielderPos, level, wielder.position()));
            flight.wielderLevel = level;
        }
        flight.wielderPos = wielder.position();
    }

    private static boolean follow(MinecraftServer server, Flight flight, Portal portal, Vec3 arrival) {
        ThrownTrident trident = flight.trident;
        skipAhead(trident, portal.at());

        Vec3 toPortal = portal.at().subtract(trident.position());
        if (toPortal.length() > SPEED) {
            Vec3 next = trident.position().add(toPortal.normalize().scale(SPEED));
            trident.snapTo(next.x, next.y, next.z);
            trident.needsSync = true;
            return false;
        }

        ServerLevel to = server.getLevel(portal.to());
        if (to == null || arrival == null) return false;

        teleporting = true;
        Entity moved = trident.teleport(new TeleportTransition(to, arrival, Vec3.ZERO,
                trident.getYRot(), trident.getXRot(), TeleportTransition.DO_NOTHING));
        teleporting = false;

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