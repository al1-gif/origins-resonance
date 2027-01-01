package net.shuuphe.originsresonance.api;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;

/**
 * implement this on an {@link net.minecraft.world.item.Item} to make it a signature weapon.
 * the item then gets passives and a description in its tooltip.
 * <p>
 * universal passives work for everyone, signature passives only for the signature origin.
 * keep the passive lists in fields and return the same objects every call. new objects
 * each call would run {@link Passive#held} and {@link Passive#unheld} every tick.
 * <p>
 * the tooltip shows your lang entries at the item's translation key plus:
 * <ul>
 * <li>{@code .universal}: the universal passive text</li>
 * <li>{@code .signature}: the signature passive text</li>
 * <li>{@code .signature.active}: optional. a line saying how to trigger the ability</li>
 * </ul>
 */
public interface SignatureWeapon {
    /**
     * the origin this weapon is made for.
     */
    Identifier signatureOrigin();

    /**
     * the kind of weapon, such as "Sword". not shown on any screen at the moment.
     */
    Component weaponType();

    /**
     * passives for whoever holds the weapon in the main hand.
     */
    default List<Passive> universalPassives() {
        return List.of();
    }

    /**
     * passives for holders who have {@link #signatureOrigin()}.
     */
    default List<Passive> signaturePassives() {
        return List.of();
    }

    /**
     * return true to stop this enchantment being applied to the weapon.
     */
    default boolean rejects(Holder<Enchantment> enchantment) {
        return false;
    }

    /**
     * whether this player has the signature origin.
     */
    default boolean isAttuned(Player player) {
        return Attunement.isAttuned(player, signatureOrigin());
    }
}