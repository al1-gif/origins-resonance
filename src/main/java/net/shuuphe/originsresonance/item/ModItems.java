package net.shuuphe.originsresonance.item;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.shuuphe.originsresonance.OriginsResonance;
import net.shuuphe.originsresonance.item.weapons.CompositeSword;
import net.shuuphe.originsresonance.item.weapons.Thruster;

import java.util.function.Function;

public final class ModItems {
    public static final Item COMPOSITE_SWORD = register("composite_sword", CompositeSword::new,
            new Item.Properties().sword(ToolMaterial.NETHERITE, 3, -2.4f));
    public static final Item THRUSTER = register("thruster", Thruster::new,
            new Item.Properties().spear(ToolMaterial.NETHERITE, 0.85f, 0.82f, 0.65f, 4, 9, 8.25f, 5.1f, 12.5f, 4.6f));

    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> {
            output.accept(COMPOSITE_SWORD);
            output.accept(THRUSTER);
        });
    }

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, OriginsResonance.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }
}