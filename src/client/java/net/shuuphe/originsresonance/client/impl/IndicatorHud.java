package net.shuuphe.originsresonance.client.impl;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudStatusBarHeightRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.shuuphe.originsresonance.OriginsResonance;
import net.shuuphe.originsresonance.api.Indicator;
import net.shuuphe.originsresonance.impl.IndicatorsPayload;

import java.util.List;
import java.util.Locale;

public final class IndicatorHud {
    private static final Identifier ID = OriginsResonance.id("indicators");
    private static final Identifier TEXTURE = OriginsResonance.id("textures/gui/indicator.png");

    private static final int TEXTURE_WIDTH = 290;
    private static final int TEXTURE_HEIGHT = 60;
    private static final int FRAME_HEIGHT = 24;
    private static final int FILL_U = 6;
    private static final int FILL_V = 48;
    private static final int FILL_WIDTH = 276;
    private static final int FILL_HEIGHT = 12;
    private static final int FILL_TOP = 4;

    private static final float SCALE = 0.25f;
    private static final int ROW = 16;

    private static List<Indicator> indicators = List.of();

    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(
                IndicatorsPayload.TYPE, (payload, context) -> indicators = payload.indicators()
        );
        ClientPlayConnectionEvents.DISCONNECT.register(
                (listener, client) -> indicators = List.of()
        );

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.BOSS_BAR, ID, IndicatorHud::extract
        );
        HudStatusBarHeightRegistry.addRight(
                ID, player -> indicators.size() * ROW
        );
    }

    private static void extract(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft client = Minecraft.getInstance();
        if (indicators.isEmpty() || client.player == null || !(client.getCameraEntity() instanceof Player))
            return;

        int right = graphics.guiWidth() / 2 + 91;
        int bottom = graphics.guiHeight() - HudStatusBarHeightRegistry.getHeight(ID) + 10;

        for (int i = 0; i < indicators.size(); i++) {
            Indicator indicator = indicators.get(i);
            int y = bottom - (i + 1) * ROW;

            String value = indicator.kind() == Indicator.Kind.STACKS
                    ? indicator.value() + "/" + indicator.max()
                    : String.format(Locale.ROOT, "%.1fs", indicator.value() / 20f);
            Component text = Component.translatable("indicator.origins-resonance.format",
                    Component.translatable(indicator.label()), value);
            int center = right - Math.round(TEXTURE_WIDTH * SCALE / 2);
            graphics.text(client.font, text, center - client.font.width(text) / 2, y, 0xFFFFFFFF, true);

            float progress = (float) indicator.value() / indicator.max();
            if (indicator.kind() == Indicator.Kind.COOLDOWN) progress = 1 - progress;
            int filled = Math.round(FILL_WIDTH * Math.clamp(progress, 0, 1));

            graphics.pose().pushMatrix();
            graphics.pose().translate(right - TEXTURE_WIDTH * SCALE, y + 9);
            graphics.pose().scale(SCALE, SCALE);
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0, 0,
                    TEXTURE_WIDTH, FRAME_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
            if (filled > 0) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, FILL_U, FILL_TOP, FILL_U, FILL_V,
                        filled, FILL_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
            }
            graphics.pose().popMatrix();
        }
    }
}