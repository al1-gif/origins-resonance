package net.shuuphe.originsresonance.client.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.shuuphe.originsresonance.api.SignatureWeapon;

import java.util.function.Supplier;

public class ModelPanel extends WeaponPanel {
    private static final float MODEL_SIZE = 0.45f;
    private static final float SPIN_DEGREES_PER_SECOND = 20;

    private float yaw;
    private float pitch;
    private boolean dragging;
    private long lastFrame = System.nanoTime();

    public ModelPanel(int x, int y, float scale, Supplier<ItemStack> weapon) {
        super(x, y, scale, weapon);
    }

    @Override
    protected Component title() {
        return Component.translatable("screen.origins-resonance.title_model");
    }

    @Override
    protected void extractContent(GuiGraphicsExtractor graphics, Font font, ItemStack stack, SignatureWeapon signature) {
        // the window texture has the nameplate baked in, so paint over it
        graphics.fill(9, 9, 162, 35, 0xFF555555);

        long now = System.nanoTime();
        float seconds = (now - lastFrame) / 1_000_000_000f;
        if (!dragging) {
            yaw += seconds * SPIN_DEGREES_PER_SECOND;
            pitch *= (float) Math.exp(-4 * seconds);
        }
        lastFrame = now;

        Minecraft client = Minecraft.getInstance();
        ItemStackRenderState item = new ItemStackRenderState();
        client.getItemModelResolver().updateForTopItem(item, stack, ItemDisplayContext.GUI, client.level, client.player, 0);

        int left = getX() + (int) (8 * scale);
        int top = getY() + (int) (9 * scale);
        int right = getX() + (int) (168 * scale);
        int bottom = getY() + (int) (168 * scale);
        graphics.guiRenderState.addPicturesInPictureState(new ItemPreviewState(item, yaw, pitch, left, top, right, bottom,
                getWidth() * MODEL_SIZE, null, PictureInPictureRenderState.getBounds(left, top, right, bottom, null)));
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        dragging = true;
        yaw += (float) deltaX;
        pitch = Mth.clamp(pitch + (float) deltaY, -60, 60);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    }
}