package com.raqib.pvpcross;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class PvpCross implements ClientModInitializer {
    private static final int RED = 0xFFFF0000;
    private static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        // Press K to turn the crosshair on or off
        KeyMapping toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "Toggle PvP Crosshair", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) enabled = !enabled;
        });

        // When off, the normal crosshair is shown
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (g, delta) -> {
            if (enabled) draw(g, delta);
            else original.extractRenderState(g, delta);
        });
    }

    private static void draw(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.getCameraType().isFirstPerson()) return;

        int x = g.guiWidth() / 2;
        int y = g.guiHeight() / 2;

        // Plus
        g.fill(x - 3, y, x + 4, y + 1, RED);
        g.fill(x, y - 3, x + 1, y + 4, RED);

        // Four L-shaped corners when aiming at a player
        if (mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof Player) {
            for (int sx = -1; sx <= 1; sx += 2) {
                for (int sy = -1; sy <= 1; sy += 2) {
                    pixel(g, x + 4 * sx, y + 4 * sy);
                    pixel(g, x + 3 * sx, y + 4 * sy);
                    pixel(g, x + 4 * sx, y + 3 * sy);
                }
            }
        }
    }

    private static void pixel(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x, y, x + 1, y + 1, RED);
    }
}
