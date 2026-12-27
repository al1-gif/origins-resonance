package net.shuuphe.originsresonance.client.origins;

import io.github.apace100.origins.origin.Origin;
import io.github.apace100.origins.registry.ModComponents;
import io.github.apace100.origins.screen.ViewOriginScreen;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.shuuphe.originsresonance.api.SignatureWeapon;
import net.shuuphe.originsresonance.client.impl.DetailPanel;
import net.shuuphe.originsresonance.client.impl.ModelPanel;
import net.shuuphe.originsresonance.client.impl.WeaponPanel;

import java.util.function.Supplier;

public final class OriginScreenHook {
    private static final int ORIGIN_WIDTH = 176;

    public static void initialize() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof ViewOriginScreen originScreen) || client.player == null) return;

            Supplier<ItemStack> weapon = () -> weaponFor(originScreen.getCurrentOrigin());
            int side = (width - ORIGIN_WIDTH) / 2;
            int gap = ModComponents.ORIGIN.get(client.player).getOrigins().size() > 1 ? 44 : 8;
            float scale = Math.min(1, (side - gap) / (float) WeaponPanel.WIDTH);
            int panelWidth = (int) (WeaponPanel.WIDTH * scale);
            int y = (height - 182) / 2;

            DetailPanel details = new DetailPanel(side + ORIGIN_WIDTH + gap, y, scale, weapon);
            Screens.getWidgets(screen).add(new ModelPanel(side - gap - panelWidth, y, scale, weapon));
            Screens.getWidgets(screen).add(details);
            ScreenMouseEvents.allowMouseScroll(screen).register((current, mouseX, mouseY, scrollX, scrollY) ->
                    !details.scroll(mouseX, mouseY, scrollY));
        });
    }

    private static ItemStack weaponFor(Origin origin) {
        if (origin == null) return ItemStack.EMPTY;
        ItemStack held = Minecraft.getInstance().player.getMainHandItem();
        boolean matches = held.getItem() instanceof SignatureWeapon weapon
                && weapon.signatureOrigin().equals(origin.getIdentifier());
        return matches ? held : ItemStack.EMPTY;
    }
}