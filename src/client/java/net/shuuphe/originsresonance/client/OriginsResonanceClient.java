package net.shuuphe.originsresonance.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.shuuphe.originsresonance.client.impl.IndicatorHud;
import net.shuuphe.originsresonance.client.impl.MarkOutline;
import net.shuuphe.originsresonance.client.impl.IllusionRenderer;
import net.shuuphe.originsresonance.client.impl.Transform;
import net.shuuphe.originsresonance.client.impl.WeaponTooltip;
import net.shuuphe.originsresonance.impl.Illusions;

public class OriginsResonanceClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        IndicatorHud.initialize();
        MarkOutline.initialize();
        Transform.initialize();
        EntityRenderers.register(Illusions.TYPE, IllusionRenderer::new);
        WeaponTooltip.initialize();
    }
}