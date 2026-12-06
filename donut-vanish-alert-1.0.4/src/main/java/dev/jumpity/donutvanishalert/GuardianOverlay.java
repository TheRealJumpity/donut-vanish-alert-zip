package dev.jumpity.donutvanishalert;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public final class GuardianOverlay {
    private static long startMs;
    private static String alertName = "";
    private static String alertReason = "";
    private static Identifier alertSkinTexture;
    private static List<String> nearbyPlayers = List.of();

    private GuardianOverlay() {}

    public static void begin(String playerName, String reason, Identifier skinTexture) {
        startMs = System.currentTimeMillis(); alertName = playerName; alertReason = reason; alertSkinTexture = skinTexture;
    }

    public static void setNearbyPlayers(List<String> players) { nearbyPlayers = new ArrayList<>(players); }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        int width = graphics.guiWidth(), height = graphics.guiHeight();

        if (VanishAlertConfig.showNearbyList && !nearbyPlayers.isEmpty()) {
            int panelWidth = 150, lineHeight = 12, rows = Math.min(nearbyPlayers.size(), 16);
            int panelHeight = 20 + rows * lineHeight + (nearbyPlayers.size() > rows ? lineHeight : 0);
            int left = width - panelWidth - 8, top = 8;
            graphics.fill(left, top, width - 6, top + panelHeight, 0xA0101018);
            graphics.text(client.font, Component.literal("Nearby players (" + nearbyPlayers.size() + ")"), left + 7, top + 6, VanishAlertConfig.color(VanishAlertConfig.accentColor, 0xFFFF5555), true);
            for (int i = 0; i < rows; i++) graphics.text(client.font, Component.literal(nearbyPlayers.get(i)), left + 7, top + 19 + i * lineHeight, 0xFFFFFFFF, true);
            if (nearbyPlayers.size() > rows) graphics.text(client.font, Component.literal("+" + (nearbyPlayers.size() - rows) + " more"), left + 7, top + 19 + rows * lineHeight, 0xFFAAAAAA, true);
        }

        if (startMs == 0L) return;
        long duration = VanishAlertConfig.alertDurationSeconds * 1000L;
        long elapsed = System.currentTimeMillis() - startMs;
        if (elapsed >= duration) { startMs = 0L; alertSkinTexture = null; return; }
        float progress = elapsed / (float) duration;
        float alpha = progress < 0.12F ? Math.min(1F, progress / 0.12F) : progress > 0.80F ? Math.max(0F, (1F - progress) / 0.20F) : 1F;
        int headSize = Math.round((42F + 18F * Math.min(1F, progress / 0.22F)) * (1F + 0.045F * (float)Math.sin(progress * Math.PI * 5F)));
        int cx = width / 2, cy = height / 2 - 30, hx = cx - headSize / 2, hy = cy - headSize / 2;
        int overlayAlpha = Math.round(105 * alpha);
        graphics.fill(0, 0, width, height, (overlayAlpha << 24) | 0x00100018);
        int pad = 5, frameAlpha = Math.round(210 * alpha);
        graphics.fill(hx - pad, hy - pad, hx + headSize + pad, hy + headSize + pad, (frameAlpha << 24) | 0x00202030);
        graphics.fill(hx - pad, hy - pad, hx + headSize + pad, hy - pad + 2, (frameAlpha << 24) | (VanishAlertConfig.color(VanishAlertConfig.accentColor, 0xFFFF5555) & 0x00FFFFFF));
        if (alertSkinTexture != null) {
            int tint = (Math.round(255 * alpha) << 24) | 0x00FFFFFF;
            graphics.blit(RenderPipelines.GUI_TEXTURED, alertSkinTexture, hx, hy, 8, 8, headSize, headSize, 8, 8, 64, 64, tint);
            graphics.blit(RenderPipelines.GUI_TEXTURED, alertSkinTexture, hx, hy, 40, 8, headSize, headSize, 8, 8, 64, 64, tint);
        }
        String title = VanishDetector.format(VanishAlertConfig.titleTemplate, alertName, alertReason);
        String subtitle = VanishDetector.format(VanishAlertConfig.subtitleTemplate, alertName, alertReason);
        int titleColor = (Math.round(255 * alpha) << 24) | (VanishAlertConfig.color(VanishAlertConfig.titleColor, 0xFFFF5555) & 0x00FFFFFF);
        int subColor = (Math.round(220 * alpha) << 24) | (VanishAlertConfig.color(VanishAlertConfig.subtitleColor, 0xFFFFFFFF) & 0x00FFFFFF);
        graphics.text(client.font, Component.literal(title), (width - client.font.width(title)) / 2, hy + headSize + 18, titleColor, true);
        graphics.text(client.font, Component.literal(subtitle), (width - client.font.width(subtitle)) / 2, hy + headSize + 34, subColor, true);
    }
}
