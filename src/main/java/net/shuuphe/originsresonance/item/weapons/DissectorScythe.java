package net.shuuphe.originsresonance.item.weapons;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.shuuphe.originsresonance.api.Passive;
import net.shuuphe.originsresonance.api.SignatureWeapon;
import net.shuuphe.originsresonance.item.passives.IncisionPassive;

import java.util.List;

public class DissectorScythe extends Item implements SignatureWeapon {
    private final List<Passive> universal = List.of(new IncisionPassive());

    public DissectorScythe(Properties properties) {
        super(properties);
    }

    @Override
    public Identifier signatureOrigin() {
        return Identifier.fromNamespaceAndPath("origins", "phantom");
    }

    @Override
    public Component weaponType() {
        return Component.translatable("weapon_type.origins-resonance.scythe");
    }

    @Override
    public List<Passive> universalPassives() {
        return universal;
    }
}