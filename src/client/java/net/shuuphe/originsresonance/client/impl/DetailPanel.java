package net.shuuphe.originsresonance.client.impl;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.shuuphe.originsresonance.api.SignatureWeapon;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

public class DetailPanel extends WeaponPanel {
    private static final int TEXT_COLOR = 0xCCCCCC;
    private static final int GOLD_COLOR = 0xE0B458;
    private static final int TOP = 36;
    private static final int BOTTOM = 168;
    private static final Identifier ACTIVE_BADGE = Identifier.fromNamespaceAndPath("origins", "textures/gui/badge/active.png");

    private int scroll;
    private int maxScroll;

    public DetailPanel(int x, int y, float scale, Supplier<ItemStack> weapon) {
        super(x, y, scale, weapon);
    }

    public boolean scroll(double mouseX, double mouseY, double amount) {
        if (!isMouseOver(mouseX, mouseY)) return false;
        scroll = Mth.clamp(scroll - (int) (amount * 11), 0, maxScroll);
        return true;
    }

    @Override
    protected Component title() {
        return Component.translatable("screen.origins-resonance.title_details");
    }

    @Override
    protected void extractContent(GuiGraphicsExtractor graphics, Font font, ItemStack stack, SignatureWeapon signature) {
        graphics.text(font, font.substrByWidth(stack.getHoverName(), WIDTH - 50).getString(), 39, 18, 0xFFFFFFFF, true);
        graphics.item(stack, 15, 14);

        String key = stack.getItem().getDescriptionId();
        Component unique = Component.translatable("screen.origins-resonance.attuned").withStyle(ChatFormatting.UNDERLINE);
        List<FormattedCharSequence> lines = new ArrayList<>();
        int uniqueLine = 0;
        for (Component line : lines(stack, key, unique)) {
            if (line == unique) uniqueLine = lines.size();
            if (line.getString().isEmpty()) lines.add(FormattedCharSequence.EMPTY);
            else lines.addAll(font.split(line, WIDTH - 32));
        }
        maxScroll = Math.max(0, lines.size() * 11 - (BOTTOM - TOP));
        scroll = Mth.clamp(scroll, 0, maxScroll);

        graphics.enableScissor(0, TOP, WIDTH, BOTTOM);
        int y = TOP - scroll;
        for (FormattedCharSequence line : lines) {
            graphics.text(font, line, 16, y, 0xFFFFFFFF, false);
            y += 11;
        }
        boolean badgeHovered = false;
        String activeKey = key + ".attuned.active";
        if (Language.getInstance().has(activeKey)) {
            int badgeX = 16 + font.width(unique) + 4;
            int badgeY = TOP - scroll + uniqueLine * 11 - 1;
            graphics.blit(RenderPipelines.GUI_TEXTURED, ACTIVE_BADGE, badgeX, badgeY, 0, 0, 9, 9, 9, 9, 9, 9);

            float localX = (mouseX - getX()) / scale;
            float localY = (mouseY - getY()) / scale;
            badgeHovered = localX >= badgeX && localX < badgeX + 9 && localY >= badgeY && localY < badgeY + 9
                    && localY >= TOP && localY < BOTTOM;
        }
        graphics.disableScissor();
        if (badgeHovered) graphics.setTooltipForNextFrame(font, Component.translatable(activeKey), mouseX, mouseY);
    }

    private List<Component> lines(ItemStack stack, String key, Component unique) {
        return List.of(
                Component.translatable("screen.origins-resonance.attack_damage", stat(stack, Attributes.ATTACK_DAMAGE, 1)),
                Component.translatable("screen.origins-resonance.attack_speed", stat(stack, Attributes.ATTACK_SPEED, 4)),
                Component.translatable("screen.origins-resonance.level", 1, 10),
                Component.translatable("screen.origins-resonance.refinement", 1).withColor(GOLD_COLOR),
                Component.empty(),
                Component.translatable("screen.origins-resonance.everyone").withStyle(ChatFormatting.UNDERLINE),
                Component.translatable(key + ".everyone").withColor(TEXT_COLOR),
                Component.empty(),
                unique,
                Component.translatable(key + ".attuned").withColor(TEXT_COLOR));
    }

    private String stat(ItemStack stack, Holder<Attribute> attribute, double base) {
        double[] total = {base};
        stack.forEachModifier(EquipmentSlot.MAINHAND, (type, modifier) -> {
            if (type.equals(attribute) && modifier.operation() == AttributeModifier.Operation.ADD_VALUE) total[0] += modifier.amount();
        });
        return String.format(Locale.ROOT, "%.1f", total[0]);
    }
}