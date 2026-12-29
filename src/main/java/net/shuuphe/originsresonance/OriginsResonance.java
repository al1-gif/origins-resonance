package net.shuuphe.originsresonance;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.shuuphe.originsresonance.api.ResonanceEntrypoint;
import net.shuuphe.originsresonance.item.ModItems;
import net.shuuphe.originsresonance.impl.EnchantmentRules;
import net.shuuphe.originsresonance.impl.MarkPayload;
import net.shuuphe.originsresonance.impl.PassiveDispatcher;
import net.shuuphe.originsresonance.impl.TransformPayload;
import net.shuuphe.originsresonance.impl.TridentRecall;
import net.shuuphe.originsresonance.origins.OriginsHook;

public class OriginsResonance implements ModInitializer {
    public static final String MOD_ID = "origins-resonance";

    @Override
    public void onInitialize() {
        if (FabricLoader.getInstance().isModLoaded("origins-legacy")) OriginsHook.initialize();
        MarkPayload.register();
        TransformPayload.initialize();
        PassiveDispatcher.initialize();
        TridentRecall.initialize();
        EnchantmentRules.initialize();
        ModItems.initialize();
        FabricLoader.getInstance().getEntrypoints(MOD_ID, ResonanceEntrypoint.class)
                .forEach(ResonanceEntrypoint::onResonanceInitialize);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}