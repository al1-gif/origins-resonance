package net.shuuphe.originsresonance.item.weapons;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import net.shuuphe.originsresonance.api.SignatureWeapon;

public class Thruster extends Item implements SignatureWeapon {
    private static final double LUNGE_STRENGTH = 0.458;
    private static final SoundEvent LUNGE_SOUND =
            SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace("item.spear.lunge_1"));

    public Thruster(Properties properties) {
        super(properties);
    }

    @Override
    public Identifier signatureOrigin() {
        return Identifier.fromNamespaceAndPath("origins", "elytrian");
    }

    @Override
    public Component weaponType() {
        return Component.translatable("weapon_type.origins-resonance.spear");
    }

    @Override
    public boolean rejects(Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.LUNGE);
    }

    private boolean canLunge(Player user) {
        if (user.isPassenger() || wearsHeavyArmor(user)) return false;
        if (isAttuned(user)) return true;
        return !user.isFallFlying() && !user.isInWater() && !user.isInLava();
    }

    private static boolean wearsHeavyArmor(Player user) {
        return armor(user, EquipmentSlot.HEAD) > 2
                || armor(user, EquipmentSlot.CHEST) > 5
                || armor(user, EquipmentSlot.LEGS) > 4
                || armor(user, EquipmentSlot.FEET) > 1;
    }

    private static double armor(Player user, EquipmentSlot slot) {
        ItemAttributeModifiers modifiers = user.getItemBySlot(slot)
                .getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        return modifiers.modifiers().stream()
                .filter(entry -> entry.attribute() == Attributes.ARMOR)
                .mapToDouble(entry -> entry.modifier().amount())
                .sum();
    }

    public void lunge(ServerPlayer player, EquipmentSlot hand) {
        if (!canLunge(player)) return;

        Vec3 impulse = player.getLookAngle()
                .addLocalCoordinates(new Vec3(0, 0, 1))
                .multiply(1, 0, 1)
                .scale(LUNGE_STRENGTH);
        player.addDeltaMovement(impulse);
        player.hurtMarked = true;
        player.needsSync = true;
        player.applyPostImpulseGraceTime(10);

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                LUNGE_SOUND, player.getSoundSource(), 1, 1);
    }
}