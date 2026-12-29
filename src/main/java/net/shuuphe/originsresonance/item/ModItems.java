package net.shuuphe.originsresonance.item;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.core.component.DataComponents;
import net.shuuphe.originsresonance.OriginsResonance;
import net.shuuphe.originsresonance.item.weapons.CompositeSword;
import net.shuuphe.originsresonance.item.weapons.ConquerorTrident;
import net.shuuphe.originsresonance.item.weapons.DirectorMace;
import net.shuuphe.originsresonance.item.weapons.FeatherBow;
import net.shuuphe.originsresonance.item.weapons.HellfireBook;
import net.shuuphe.originsresonance.item.weapons.Thruster;

import java.util.function.Function;

public final class ModItems {
    public static final Item COMPOSITE_SWORD = register("composite_sword", CompositeSword::new,
            new Item.Properties().sword(ToolMaterial.NETHERITE, 3, -2.4f));
    public static final Item THRUSTER = register("thruster", Thruster::new,
            new Item.Properties().spear(ToolMaterial.NETHERITE, 0.85f, 0.82f, 0.65f, 4, 9, 8.25f, 5.1f, 12.5f, 4.6f));
    public static final Item DIRECTOR_MACE = register("director_mace", DirectorMace::new,
            new Item.Properties().rarity(Rarity.EPIC).durability(2031).enchantable(15)
                    .repairable(Items.BREEZE_ROD)
                    .component(DataComponents.TOOL, MaceItem.createToolProperties())
                    .component(DataComponents.WEAPON, new Weapon(1))
                    .attributes(MaceItem.createAttributes()));
    public static final Item CONQUEROR_TRIDENT = register("conqueror_trident", ConquerorTrident::new,
            new Item.Properties().rarity(Rarity.EPIC).durability(2031).enchantable(1)
                    .component(DataComponents.TOOL, TridentItem.createToolProperties())
                    .component(DataComponents.WEAPON, new Weapon(1))
                    .attributes(TridentItem.createAttributes()));

    public static final Item FEATHER_BOW = register("feather_bow", FeatherBow::new,
            new Item.Properties().rarity(Rarity.EPIC).durability(2031).enchantable(1));
    public static final Item HELLFIRE_BOOK = register("hellfire_book", HellfireBook::new,
            new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant());

    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> {
            output.accept(COMPOSITE_SWORD);
            output.accept(THRUSTER);
            output.accept(DIRECTOR_MACE);
            output.accept(CONQUEROR_TRIDENT);
            output.accept(FEATHER_BOW);
            output.accept(HELLFIRE_BOOK);
        });
    }

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, OriginsResonance.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }
}