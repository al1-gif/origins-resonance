package net.shuuphe.originsresonance.client.impl;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

public record ItemPreviewState(ItemStackRenderState item, float yaw, float pitch, int x0, int y0, int x1, int y1,
                               float scale, ScreenRectangle scissorArea, ScreenRectangle bounds) implements PictureInPictureRenderState {
}