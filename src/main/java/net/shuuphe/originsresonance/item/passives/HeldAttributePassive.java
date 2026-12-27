package net.shuuphe.originsresonance.item.passives;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.shuuphe.originsresonance.api.Passive;

import java.util.function.Predicate;

public class HeldAttributePassive implements Passive {
    private final Holder<Attribute> attribute;
    private final AttributeModifier modifier;
    private final Predicate<ServerPlayer> condition;

    public HeldAttributePassive(Holder<Attribute> attribute, Identifier id, double amount,
                                AttributeModifier.Operation operation, Predicate<ServerPlayer> condition) {
        this.attribute = attribute;
        this.modifier = new AttributeModifier(id, amount, operation);
        this.condition = condition;
    }

    @Override
    public void tick(ServerPlayer player) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;

        if (!condition.test(player)) {
            instance.removeModifier(modifier.id());
        } else if (!instance.hasModifier(modifier.id())) {
            instance.addTransientModifier(modifier);
        }
    }

    @Override
    public void unheld(ServerPlayer player) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null) instance.removeModifier(modifier.id());
    }
}