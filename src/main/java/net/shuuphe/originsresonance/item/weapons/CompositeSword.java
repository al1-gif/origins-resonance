package net.shuuphe.originsresonance.item.weapons;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.shuuphe.originsresonance.api.Passive;
import net.shuuphe.originsresonance.api.SignatureWeapon;
import net.shuuphe.originsresonance.item.passives.LowerDetectionPassive;
import net.shuuphe.originsresonance.item.passives.RiftSwapPassive;

import java.util.List;

public class CompositeSword extends Item implements SignatureWeapon {
    private final List<Passive> signature = List.of(new RiftSwapPassive());

    public CompositeSword(Properties properties) {
        super(properties);
    }

    @Override
    public Identifier signatureOrigin() {
        return Identifier.fromNamespaceAndPath("origins", "enderian");
    }

    @Override
    public Component weaponType() {
        return Component.translatable("weapon_type.origins-resonance.sword");
    }

    @Override
    public List<Passive> signaturePassives() {
        return signature;
    }

    private final List<Passive> universal = List.of(new LowerDetectionPassive(EntityType.ENDERMAN, 0.88));

    @Override
    public List<Passive> universalPassives() {
        return universal;
    }
}