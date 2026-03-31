package dev.mutatingitems.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Top-right HUD: time until next mutation swap.
 */
@Environment(EnvType.CLIENT)
public final class MutationHudRenderer {
    private MutationHudRenderer() {
    }

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || mc.level == null) {
            return;
        }
        if (!MutationHudState.shouldDraw()) {
            return;
        }
        int ticks = MutationHudState.getTicksRemaining();
        int seconds = (ticks + 19) / 20;
        int minutes = seconds / 60;
        int sec = seconds % 60;
        String timeStr = minutes > 0 ? String.format("%d:%02d", minutes, sec) : seconds + "s";
        Component line = Component.translatable("mutatingitems.hud.countdown", timeStr);

        int textW = mc.font.width(line);
        int pad = 6;
        int x = mc.getWindow().getGuiScaledWidth() - textW - pad;
        int y = pad;

        graphics.drawString(mc.font, line, x, y, 0xFFE6A0, true);
    }
}
