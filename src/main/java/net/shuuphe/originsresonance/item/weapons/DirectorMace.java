package net.shuuphe.originsresonance.item.weapons;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.MaceItem;
import net.shuuphe.originsresonance.OriginsResonance;
import net.shuuphe.originsresonance.api.Passive;
import net.shuuphe.originsresonance.api.SignatureWeapon;
import net.shuuphe.originsresonance.item.passives.HeldAttributePassive;

import java.util.List;

public class DirectorMace extends MaceItem implements SignatureWeapon {
    private final List<Passive> universal = List.of(
            new HeldAttributePassive(Attributes.MAX_HEALTH, OriginsResonance.id("director_health"),
                    4, AttributeModifier.Operation.ADD_VALUE, player -> true),
            new HeldAttributePassive(Attributes.MOVEMENT_SPEED, OriginsResonance.id("director_weight_speed"),
                    -0.4, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, player -> !isAttuned(player)),
            new HeldAttributePassive(Attributes.ATTACK_SPEED, OriginsResonance.id("director_weight_swing"),
                    -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, player -> !isAttuned(player)));

    private final List<Passive> signature = List.of(
            new HeldAttributePassive(Attributes.ATTACK_DAMAGE, OriginsResonance.id("director_shulk_damage"),
                    4, AttributeModifier.Operation.ADD_VALUE, player -> true),
            new HeldAttributePassive(Attributes.KNOCKBACK_RESISTANCE, OriginsResonance.id("director_shulk_footing"),
                    1, AttributeModifier.Operation.ADD_VALUE, player -> true));

    public DirectorMace(Properties properties) {
        super(properties);
    }

    @Override
    public Identifier signatureOrigin() {
        return Identifier.fromNamespaceAndPath("origins", "shulk");
    }

    @Override
    public Component weaponType() {
        return Component.translatable("weapon_type.origins-resonance.mace");
    }

    @Override
    public List<Passive> universalPassives() {
        return universal;
    }

    @Override
    public List<Passive> signaturePassives() {
        return signature;
    }
}