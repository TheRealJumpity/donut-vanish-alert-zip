package dev.jumpity.donutvanishalert;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class GuardianOverlay {
    private static final long DURATION_MS = 5000L;
    private static long startMs;
    private static String alertName = "";
    private static String alertReason = "";
    private static List<String> nearbyPlayers = List.of();

    private GuardianOverlay() {
    }

    public static void begin(String playerName, String reason) {
        startMs = System.currentTimeMillis();
        alertName = playerName;
        alertReason = reason;
    }

    public static void setNearbyPlayers(List<String> players) {
        nearbyPlayers = new ArrayList<>(players);
    }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();

        // Persistent nearby-player panel in the top-right corner.
        if (!nearbyPlayers.isEmpty()) {
            int panelWidth = 150;
            int lineHeight = 12;
            int panelHeight = 20 + nearbyPlayers.size() * lineHeight;
            int left = width - panelWidth - 8;
            int top = 8;
            graphics.fill(left, top, width - 6, top + panelHeight, 0xA0101018);
            graphics.text(client.font, Component.literal("Nearby players (" + nearbyPlayers.size() + ")"),
                    left + 7, top + 6, 0xFFFF5555, true);

            int visibleRows = Math.min(nearbyPlayers.size(), 20);
            for (int i = 0; i < visibleRows; i++) {
                String name = nearbyPlayers.get(i);
                graphics.text(client.font, Component.literal(name), left + 7,
                        top + 19 + i * lineHeight, 0xFFFFFFFF, true);
            }
            if (nearbyPlayers.size() > visibleRows) {
                graphics.text(client.font,
                        Component.literal("+" + (nearbyPlayers.size() - visibleRows) + " more"),
                        left + 7, top + 19 + visibleRows * lineHeight, 0xFFAAAAAA, true);
            }
        }

        // Brief center-screen alert when someone enters the area.
        if (startMs == 0L) {
            return;
        }

        long elapsed = System.currentTimeMillis() - startMs;
        if (elapsed >= DURATION_MS) {
            startMs = 0L;
            return;
        }

        float progress = elapsed / (float) DURATION_MS;
        float alpha = progress < 0.12F
                ? Math.min(1.0F, progress / 0.12F)
                : progress > 0.80F
                    ? Math.max(0.0F, (1.0F - progress) / 0.20F)
                    : 1.0F;

        int overlayAlpha = Math.round(105 * alpha);
        graphics.fill(0, 0, width, height, (overlayAlpha << 24) | 0x00100018);

        String title = alertName + " detected nearby.";
        String subtitle = alertReason;
        int titleColor = (Math.round(255 * alpha) << 24) | 0x00FF5555;
        int subtitleColor = (Math.round(220 * alpha) << 24) | 0x00FFFFFF;

        graphics.text(client.font, Component.literal(title),
                (width - client.font.width(title)) / 2, height / 2 - 5, titleColor, true);
        graphics.text(client.font, Component.literal(subtitle),
                (width - client.font.width(subtitle)) / 2, height / 2 + 12, subtitleColor, true);
    }
}
