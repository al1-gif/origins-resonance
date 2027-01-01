package net.shuuphe.originsresonance.client.impl;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.shuuphe.originsresonance.api.SignatureWeapon;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * puts the weapons description in its tooltip.
 * the mouse wheel scrolls when it doesnt fit the screen.
 */
// removed old model preview with its description with this.
public final class WeaponTooltip {
    private static final int WRAP_WIDTH = 200;
    private static final int LINE_HEIGHT = 10;

    private static Item shown;
    private static long shownAt;
    private static int scroll;
    private static int maxScroll;

    public static void initialize() {
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            if (!(stack.getItem() instanceof SignatureWeapon) || lines.isEmpty()) return;
            lines.addAll(1, description(stack));
            fitToScreen(stack, lines);
        });

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) ->
                ScreenMouseEvents.allowMouseScroll(screen).register((current, mouseX, mouseY, scrollX, scrollY) -> {
                    if (maxScroll == 0 || !hovering()) return true;
                    scroll = Mth.clamp(scroll - (int) Math.signum(scrollY) * 2, 0, maxScroll);
                    return false;
                }));
    }

    private static boolean hovering() {
        return Util.getMillis() - shownAt < 100;
    }

    private static List<Component> description(ItemStack stack) {
        String key = stack.getItem().getDescriptionId();
        List<Component> lines = new ArrayList<>();

        lines.add(Component.translatable("tooltip.origins-resonance.level", 1, 10).withStyle(ChatFormatting.DARK_GRAY));
        lines.add(Component.translatable("tooltip.origins-resonance.refinement", 1).withStyle(ChatFormatting.GOLD));
        lines.add(Component.empty());

        lines.add(Component.translatable("tooltip.origins-resonance.universal").withStyle(ChatFormatting.GREEN));
        wrap(lines, Component.translatable(key + ".universal").withStyle(ChatFormatting.GRAY));
        lines.add(Component.empty());

        lines.add(Component.translatable("tooltip.origins-resonance.signature").withStyle(ChatFormatting.GREEN));
        wrap(lines, Component.translatable(key + ".signature").withStyle(ChatFormatting.GRAY));
        if (Language.getInstance().has(key + ".signature.active")) {
            wrap(lines, Component.translatable(key + ".signature.active").withStyle(ChatFormatting.DARK_AQUA));
        }
        lines.add(Component.empty());
        return lines;
    }

    private static void wrap(List<Component> lines, Component text) {
        Minecraft.getInstance().font.getSplitter().splitLines(text, WRAP_WIDTH, Style.EMPTY).forEach(part -> {
            MutableComponent line = Component.empty();
            part.visit((style, string) -> {
                line.append(Component.literal(string).setStyle(style));
                return Optional.empty();
            }, Style.EMPTY);
            lines.add(line);
        });
    }

    private static void fitToScreen(ItemStack stack, List<Component> lines) {
        Minecraft client = Minecraft.getInstance();
        if (!client.isSameThread()) return;

        if (shown != stack.getItem() || !hovering()) scroll = 0;
        shown = stack.getItem();
        shownAt = Util.getMillis();

        int room = Math.max(5, (client.getWindow().getGuiScaledHeight() - 20) / LINE_HEIGHT - 1);
        List<Component> body = new ArrayList<>(lines.subList(1, lines.size()));
        maxScroll = Math.max(0, body.size() - room);
        scroll = Math.min(scroll, maxScroll);
        if (maxScroll == 0) return;

        lines.subList(1, lines.size()).clear();
        lines.addAll(body.subList(scroll, scroll + room));
    }
}