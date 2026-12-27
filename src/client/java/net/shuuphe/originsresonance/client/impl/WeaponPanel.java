package net.shuuphe.originsresonance.client.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.shuuphe.originsresonance.api.SignatureWeapon;

import java.util.function.Supplier;

public abstract class WeaponPanel extends AbstractWidget {
    public static final int WIDTH = 176;
    protected static final int HEIGHT = 176;
    private static final Identifier WINDOW = Identifier.fromNamespaceAndPath("origins", "textures/gui/choose_origin.png");

    private final Supplier<ItemStack> weapon;
    protected final float scale;
    protected int mouseX;
    protected int mouseY;

    protected WeaponPanel(int x, int y, float scale, Supplier<ItemStack> weapon) {
        super(x, y, (int) (WIDTH * scale), (int) (HEIGHT * scale), Component.empty());
        this.scale = scale;
        this.weapon = weapon;
    }

    protected abstract Component title();

    protected abstract void extractContent(GuiGraphicsExtractor graphics, Font font, ItemStack stack, SignatureWeapon signature);

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        ItemStack stack = weapon.get();
        if (!(stack.getItem() instanceof SignatureWeapon signature)) return;
        Font font = Minecraft.getInstance().font;

        graphics.pose().pushMatrix();
        graphics.pose().translate(getX(), getY());
        graphics.pose().scale(scale, scale);
        for (int x = 0; x < 163; x += 16) {
            for (int y = 16; y < 169; y += 16) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, WINDOW, x, y, WIDTH, 0, Math.min(16, 163 - x), Math.min(16, 169 - y), 256, 256);
            }
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, WINDOW, 0, 0, 0, 0, WIDTH, HEIGHT, WIDTH, 182, 256, 256);
        graphics.centeredText(font, title().getString(), WIDTH / 2, -15, 0xFFFFFFFF);
        extractContent(graphics, font, stack, signature);
        graphics.pose().popMatrix();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}