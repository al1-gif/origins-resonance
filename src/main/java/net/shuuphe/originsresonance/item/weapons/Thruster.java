package net.shuuphe.originsresonance.item.weapons;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.shuuphe.originsresonance.api.SignatureWeapon;

public class Thruster extends Item implements SignatureWeapon {
    private static final double DASH_STRENGTH = 0.9;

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

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        InteractionResult result = super.use(level, user, hand);
        if (result.consumesAction() && user instanceof ServerPlayer player) dash(player);
        return result;
    }

    private void dash(ServerPlayer player) {
        Vec3 look = player.getLookAngle().scale(DASH_STRENGTH);
        player.push(look.x, look.y, look.z);
        player.hurtMarked = true;
        if (!isAttuned(player)) player.causeFoodExhaustion(4);
    }
}