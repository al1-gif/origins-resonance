package net.shuuphe.originsresonance.item.weapons;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.shuuphe.originsresonance.api.Passive;
import net.shuuphe.originsresonance.api.SignatureWeapon;
import net.shuuphe.originsresonance.item.passives.SwimChargePassive;

import java.util.List;

public class ConquerorTrident extends TridentItem implements SignatureWeapon {
    private final SwimChargePassive swimCharge = new SwimChargePassive();
    private final List<Passive> signature = List.of(swimCharge);

    public ConquerorTrident(Properties properties) {
        super(properties);
    }

    @Override
    public Identifier signatureOrigin() {
        return Identifier.fromNamespaceAndPath("origins", "merling");
    }

    @Override
    public Component weaponType() {
        return Component.translatable("weapon_type.origins-resonance.trident");
    }

    @Override
    public List<Passive> signaturePassives() {
        return signature;
    }

    @Override
    public boolean rejects(Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.LOYALTY);
    }

    public float thrownDamageMultiplier(ServerPlayer player) {
        return isAttuned(player) ? swimCharge.damageMultiplier(player) : 1;
    }
}