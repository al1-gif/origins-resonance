package net.shuuphe.originsresonance.client.impl;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;

public class ItemPreviewRenderer extends PictureInPictureRenderer<ItemPreviewState> {
    public ItemPreviewRenderer(MultiBufferSource.BufferSource bufferSource) {
        super(bufferSource);
    }

    @Override
    public Class<ItemPreviewState> getRenderStateClass() {
        return ItemPreviewState.class;
    }

    @Override
    protected void renderToTexture(ItemPreviewState state, PoseStack poseStack) {
        Minecraft client = Minecraft.getInstance();
        client.gameRenderer.getLighting().setupFor(state.item().usesBlockLight() ? Lighting.Entry.ITEMS_3D : Lighting.Entry.ITEMS_FLAT);

        poseStack.scale(1, -1, -1);
        poseStack.mulPose(Axis.XP.rotationDegrees(state.pitch()));
        poseStack.mulPose(Axis.YP.rotationDegrees(state.yaw()));

        FeatureRenderDispatcher dispatcher = client.gameRenderer.getFeatureRenderDispatcher();
        state.item().submit(poseStack, dispatcher.getSubmitNodeStorage(), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        dispatcher.renderAllFeatures();
    }

    @Override
    protected float getTranslateY(int height, int guiScale) {
        return height / 2f;
    }

    @Override
    protected String getTextureLabel() {
        return "origins resonance item preview";
    }
}