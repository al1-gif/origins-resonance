package net.shuuphe.originsresonance.item.weapons;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BowItem;
import net.shuuphe.originsresonance.OriginsResonance;
import net.shuuphe.originsresonance.api.Passive;
import net.shuuphe.originsresonance.api.SignatureWeapon;
import net.shuuphe.originsresonance.item.passives.HeldAttributePassive;
import net.shuuphe.originsresonance.item.passives.WindburstPassive;

import java.util.List;

public class FeatherBow extends BowItem implements SignatureWeapon {
    private final WindburstPassive windburst = new WindburstPassive();
    private final List<Passive> signature = List.of(windburst);
    private final List<Passive> universal = List.of(
            new HeldAttributePassive(Attributes.MOVEMENT_SPEED, OriginsResonance.id("feather_bow_speed"),
                    0.08, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, player -> true));

    public FeatherBow(Properties properties) {
        super(properties);
    }

    @Override
    public Identifier signatureOrigin() {
        return Identifier.fromNamespaceAndPath("origins", "avian");
    }

    @Override
    public Component weaponType() {
        return Component.translatable("weapon_type.origins-resonance.bow");
    }

    @Override
    public List<Passive> universalPassives() {
        return universal;
    }

    @Override
    public List<Passive> signaturePassives() {
        return signature;
    }

    public WindburstPassive windburst() {
        return windburst;
    }
}