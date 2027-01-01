package net.shuuphe.originsresonance.impl;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.shuuphe.originsresonance.OriginsResonance;
import net.shuuphe.originsresonance.api.Indicator;
import net.shuuphe.originsresonance.entity.Illusion;
import net.shuuphe.originsresonance.api.SignatureWeapon;
import net.shuuphe.originsresonance.item.ModItems;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class Illusions {
    private static final int ILLUSION_COUNT = 12;
    private static final int DURATION = 25 * 20;
    private static final int COOLDOWN = 180 * 20;
    public static final int OUTLINE_COLOR = 0xFF3B1E54;

    private static final AttachmentType<Long> READY_AT = AttachmentRegistry.create(
            OriginsResonance.id("illusion_ready"),
            builder -> builder.persistent(Codec.LONG).copyOnDeath());

    public static final EntityType<Illusion> TYPE = register();

    public static final AttachmentType<Boolean> VULNERABLE = AttachmentRegistry.create(
            OriginsResonance.id("vulnerable"),
            builder -> builder.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all()));

    private static final AttachmentType<IllusionState> ILLUSION = AttachmentRegistry.create(
            OriginsResonance.id("illusion"),
            builder -> builder.persistent(IllusionState.CODEC));

    private static final Map<UUID, Illusion[]> SUMMONED = new HashMap<>();

    private record IllusionState(int left, List<Float> health) {
        static final Codec<IllusionState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("left").forGetter(IllusionState::left),
                Codec.FLOAT.listOf().fieldOf("health").forGetter(IllusionState::health)
        ).apply(instance, IllusionState::new));
    }

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(TYPE,
                Mob.createMobAttributes().add(Attributes.ATTACK_DAMAGE, 1));
        ServerTickEvents.END_SERVER_TICK.register(Illusions::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> SUMMONED.clear());
        ServerPlayConnectionEvents.DISCONNECT.register(
                (listener, server) -> SUMMONED.remove(listener.player.getUUID()));
    }

    private static EntityType<Illusion> register() {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE,
                OriginsResonance.id("illusion"));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
                EntityType.Builder.<Illusion>of(Illusion::new, MobCategory.MISC)
                        .sized(0.6f, 1.8f).noSave().build(key));
    }

    public static boolean isActive(ServerPlayer player) {
        return player.hasAttached(ILLUSION);
    }

    public static void indicators(ServerPlayer player, List<Indicator> indicators) {
        IllusionState state = player.getAttached(ILLUSION);
        if (state != null) {
            indicators.add(Indicator.timer("indicator.origins-resonance.illusion", state.left(), DURATION));
            return;
        }
        long left = cooldownLeft(player);
        if (left > 0) indicators.add(Indicator.cooldown("indicator.origins-resonance.illusion_cooldown", (int) left, COOLDOWN));
    }

    public static void summon(ServerPlayer player) {
        if (isActive(player)) return;

        ServerLevel level = (ServerLevel) player.level();
        if (cooldownLeft(player) > 0) return;

        List<Float> health = new ArrayList<>();
        for (int i = 0; i < ILLUSION_COUNT; i++) health.add(player.getMaxHealth());

        SUMMONED.remove(player.getUUID());
        player.setAttached(ILLUSION, new IllusionState(DURATION, health));
        player.setAttached(READY_AT, level.getGameTime() + DURATION + COOLDOWN);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 1, 1);
    }

    private static Illusion createIllusion(ServerPlayer player, ServerLevel level, int index) {
        Illusion illusion = new Illusion(TYPE, level);
        illusion.setOwner(player);

        double angle = Math.PI * 2 * index / ILLUSION_COUNT;
        illusion.snapTo(player.getX() + Math.cos(angle) * 1.5, player.getY(), player.getZ() + Math.sin(angle) * 1.5);
        if (!level.noCollision(illusion)) illusion.snapTo(player.getX(), player.getY(), player.getZ());
        illusion.setYRot(player.getYRot());

        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            illusion.setItemSlot(slot, player.getItemBySlot(slot).copy());
        }
        illusion.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.DISSECTOR_SCYTHE));

        illusion.getAttribute(Attributes.MAX_HEALTH).setBaseValue(player.getMaxHealth());
        illusion.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.3);
        illusion.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(32);
        illusion.setHealth(illusion.getMaxHealth());
        return illusion;
    }

    private static void tick(MinecraftServer server) {
        server.getPlayerList().getPlayers().forEach(Illusions::tick);
    }

    private static void tick(ServerPlayer player) {
        IllusionState state = player.getAttached(ILLUSION);
        if (state == null) return;

        if (state.left() <= 1 || !player.isAlive() || !isStillAttuned(player)) {
            end(player);
            return;
        }

        weaken(player);
        if (!player.hasAttached(VULNERABLE)) player.setAttached(VULNERABLE, true);
        player.setAttached(ILLUSION, new IllusionState(state.left() - 1, keepIllusions(player, state.health())));
    }

    private static List<Float> keepIllusions(ServerPlayer player, List<Float> saved) {
        ServerLevel level = (ServerLevel) player.level();
        Illusion[] illusions = SUMMONED.computeIfAbsent(player.getUUID(), id -> new Illusion[saved.size()]);
        List<Float> health = new ArrayList<>(saved);

        for (int i = 0; i < illusions.length && i < health.size(); i++) {
            if (health.get(i) <= 0) continue;

            Illusion illusion = illusions[i];
            if (illusion != null && illusion.isDeadOrDying()) {
                health.set(i, 0f);
            } else if (illusion == null || illusion.isRemoved() || illusion.level() != level) {
                if (illusion != null) illusion.discard();
                illusions[i] = createIllusion(player, level, i);
                illusions[i].setHealth(health.get(i));
                level.addFreshEntity(illusions[i]);
            } else {
                health.set(i, illusion.getHealth());
            }
        }
        return health;
    }

    private static void end(ServerPlayer player) {
        Illusion[] illusions = SUMMONED.remove(player.getUUID());
        if (illusions != null) {
            for (Illusion illusion : illusions) {
                if (illusion != null) illusion.discard();
            }
        }
        restore(player);
        player.removeAttached(VULNERABLE);
        player.removeAttached(ILLUSION);
        player.setAttached(READY_AT, player.level().getGameTime() + COOLDOWN);
    }

    private static long cooldownLeft(ServerPlayer player) {
        return player.getAttachedOrElse(READY_AT, 0L) - player.level().getGameTime();
    }

    private static boolean isStillAttuned(ServerPlayer player) {
        return ((SignatureWeapon) ModItems.DISSECTOR_SCYTHE).isAttuned(player);
    }

    private static void weaken(ServerPlayer player) {
        add(player, Attributes.ARMOR, "vulnerable_armor", -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        add(player, Attributes.ARMOR_TOUGHNESS, "vulnerable_toughness", -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        add(player, Attributes.ATTACK_DAMAGE, "vulnerable_weakness", -4, AttributeModifier.Operation.ADD_VALUE);
        add(player, Attributes.MOVEMENT_SPEED, "vulnerable_slowness", -0.15, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    private static void restore(ServerPlayer player) {
        remove(player, Attributes.ARMOR, "vulnerable_armor");
        remove(player, Attributes.ARMOR_TOUGHNESS, "vulnerable_toughness");
        remove(player, Attributes.ATTACK_DAMAGE, "vulnerable_weakness");
        remove(player, Attributes.MOVEMENT_SPEED, "vulnerable_slowness");
    }

    private static void add(ServerPlayer player, Holder<Attribute> attribute, String name,
                            double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null && !instance.hasModifier(OriginsResonance.id(name))) {
            instance.addTransientModifier(new AttributeModifier(OriginsResonance.id(name), amount, operation));
        }
    }

    private static void remove(ServerPlayer player, Holder<Attribute> attribute, String name) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null) instance.removeModifier(OriginsResonance.id(name));
    }
}