package net.shuuphe.originsresonance.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.shuuphe.originsresonance.client.impl.ItemPreviewRenderer;
import net.shuuphe.originsresonance.client.impl.MarkGlow;
import net.shuuphe.originsresonance.client.impl.TransformKey;
import net.shuuphe.originsresonance.client.origins.OriginScreenHook;

public class OriginsResonanceClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MarkGlow.initialize();
        TransformKey.initialize();
        PictureInPictureRendererRegistry.register(context -> new ItemPreviewRenderer(context.bufferSource()));
        if (FabricLoader.getInstance().isModLoaded("origins-legacy")) OriginScreenHook.initialize();
    }
}