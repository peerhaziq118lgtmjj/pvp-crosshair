package com.raqib.pvpcross;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

public class PvpCross implements ClientModInitializer {
    private static final int RED = 0xFFFF0000;

    @Override
    public void onInitializeClient() {
        // Draw our crosshair instead of the normal one
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> PvpCross::draw);
    }

    private static void draw(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.getCameraType().isFirstPerson()) return;

        int x = g.guiWidth() / 2;
        int y = g.guiHeight() / 2;

        // Plus
        g.fill(x - 1, y, x + 2, y + 1, RED);
        g.fill(x, y - 1, x + 1, y + 2, RED);

        // Four L-shaped corners when aiming at a player
        if (mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof Player) {
            for (int sx = -1; sx <= 1; sx += 2) {
                for (int sy = -1; sy <= 1; sy += 2) {
                    pixel(g, x + 2 * sx, y + 2 * sy);
                    pixel(g, x + 3 * sx, y + 2 * sy);
                    pixel(g, x + 2 * sx, y + 3 * sy);
                }
            }
        }
    }

    private static void pixel(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x, y, x + 1, y + 1, RED);
    }
}
