package net.shuuphe.originsresonance.item.weapons;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.shuuphe.originsresonance.OriginsResonance;
import net.shuuphe.originsresonance.api.Passive;
import net.shuuphe.originsresonance.api.SignatureWeapon;
import net.shuuphe.originsresonance.item.passives.HellfireFirePassive;
import net.shuuphe.originsresonance.item.passives.HellfireMeleePassive;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * one weapon, two forms. catalyst and scythe which can be used by transfrm key
 */
public class HellfireBook extends Item implements SignatureWeapon {
    private static final DataComponentType<Boolean> SCYTHE = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE, OriginsResonance.id("scythe"),
            DataComponentType.<Boolean>builder()
                    .persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

    private static final ItemAttributeModifiers SCYTHE_ATTRIBUTES = ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 7,
                    AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -3,
                    AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .build();

    private static final int COOLDOWN_TICKS = 3 * 20;

    private final List<Passive> universal = List.of(new HellfireFirePassive(), new HellfireMeleePassive());

    public HellfireBook(Properties properties) {
        super(properties);
    }

    public static boolean isHeldBy(Entity entity) {
        return entity instanceof Player player && player.getMainHandItem().getItem() instanceof HellfireBook;
    }

    // decided to change dat deep lava swimming is only for signature origin
    public static boolean canSwimInLava(Entity entity) {
        return entity instanceof Player player && player.getMainHandItem().getItem() instanceof HellfireBook book
                && book.isAttuned(player);
    }

    public static boolean isScythe(ItemStack stack) {
        return stack.has(SCYTHE);
    }

    public static void setScythe(ItemStack stack, boolean scythe) {
        if (scythe) {
            stack.set(SCYTHE, true);
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, SCYTHE_ATTRIBUTES);
        } else {
            stack.remove(SCYTHE);
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        }
    }

    @Override
    public Identifier signatureOrigin() {
        return Identifier.fromNamespaceAndPath("origins", "blazeborn");
    }

    @Override
    public Component weaponType() {
        return Component.translatable("weapon_type.origins-resonance.catalyst_scythe");
    }

    @Override
    public List<Passive> universalPassives() {
        return universal;
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || isScythe(user.getItemInHand(hand))) return InteractionResult.PASS;
        if (user instanceof ServerPlayer player) cast(player, player.getItemInHand(hand));
        return InteractionResult.SUCCESS;
    }

    // anyone else who ends up with the scythe form gets the book
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        if (isScythe(stack) && entity instanceof ServerPlayer player && !isAttuned(player)) setScythe(stack, false);
    }

    private void cast(ServerPlayer player, ItemStack stack) {
        player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);

        ServerLevel level = (ServerLevel) player.level();
        Vec3 look = player.getLookAngle();
        HellfireBolt bolt = new HellfireBolt(level, player, look);
        bolt.setPos(player.getEyePosition().add(look).subtract(0, 0.5, 0));
        level.addFreshEntity(bolt);

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GHAST_SHOOT, SoundSource.PLAYERS, 1, 1);
    }
}