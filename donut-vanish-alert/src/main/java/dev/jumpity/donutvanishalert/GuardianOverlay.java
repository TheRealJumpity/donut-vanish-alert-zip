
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
    private static final long DURATION_MS = 5000L;

    private static long startMs;
    private static String alertName = "";
    private static String alertReason = "";
    private static Identifier alertSkinTexture;

    private static List<String> nearbyPlayers = List.of();

    private GuardianOverlay() {}

    public static void begin(
            String playerName,
            String reason,
            Identifier skinTexture
    ) {
        startMs = System.currentTimeMillis();
        alertName = playerName;
        alertReason = reason;
        alertSkinTexture = skinTexture;
    }

    public static void setNearbyPlayers(List<String> players) {
        nearbyPlayers = new ArrayList<>(players);
    }

    public static void render(
            GuiGraphicsExtractor graphics,
            DeltaTracker deltaTracker
    ) {
        Minecraft client = Minecraft.getInstance();

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();

        // TOP-RIGHT NEARBY PLAYER LIST
        if (!nearbyPlayers.isEmpty()) {
            int panelWidth = 150;
            int lineHeight = 12;
            int visibleRows = Math.min(nearbyPlayers.size(), 20);

            int panelHeight = 20 + visibleRows * lineHeight
                    + (nearbyPlayers.size() > visibleRows ? lineHeight : 0);

            int left = width - panelWidth - 8;
            int top = 8;

            graphics.fill(
                    left, top,
                    width - 6, top + panelHeight,
                    0xA0101018
            );

            graphics.text(
                    client.font,
                    Component.literal("Nearby players (" + nearbyPlayers.size() + ")"),
                    left + 7, top + 6,
                    0xFFFF5555,
                    true
            );

            for (int i = 0; i < visibleRows; i++) {
                graphics.text(
                        client.font,
                        Component.literal(nearbyPlayers.get(i)),
                        left + 7,
                        top + 19 + i * lineHeight,
                        0xFFFFFFFF,
                        true
                );
            }

            if (nearbyPlayers.size() > visibleRows) {
                graphics.text(
                        client.font,
                        Component.literal("+" + (nearbyPlayers.size() - visibleRows) + " more"),
                        left + 7,
                        top + 19 + visibleRows * lineHeight,
                        0xFFAAAAAA,
                        true
                );
            }
        }

        // CENTER ALERT
        if (startMs == 0L) return;

        long elapsed = System.currentTimeMillis() - startMs;

        if (elapsed >= DURATION_MS) {
            startMs = 0L;
            alertSkinTexture = null;
            return;
        }

        float progress = elapsed / (float) DURATION_MS;

        float alpha = progress < 0.12F
                ? Math.min(1.0F, progress / 0.12F)
                : progress > 0.80F
                    ? Math.max(0.0F, (1.0F - progress) / 0.20F)
                    : 1.0F;

        // Smooth zoom animation
        float intro = Math.min(1.0F, progress / 0.22F);
        float pulse = 1.0F +
                0.045F * (float) Math.sin(progress * Math.PI * 5.0);

        int headSize = Math.round((42.0F + 18.0F * intro) * pulse);

        int centerX = width / 2;
        int centerY = height / 2 - 30;

        int headX = centerX - headSize / 2;
        int headY = centerY - headSize / 2;

        // Dark guardian-style screen tint
        int overlayAlpha = Math.round(105 * alpha);

        graphics.fill(
                0, 0, width, height,
                (overlayAlpha << 24) | 0x00100018
        );

        // Head frame
        int padding = 5;
        int frameAlpha = Math.round(210 * alpha);

        graphics.fill(
                headX - padding,
                headY - padding,
                headX + headSize + padding,
                headY + headSize + padding,
                (frameAlpha << 24) | 0x00202030
        );

        // Red accent
        graphics.fill(
                headX - padding,
                headY - padding,
                headX + headSize + padding,
                headY - padding + 2,
                (frameAlpha << 24) | 0x00FF5555
        );

        // Actual Minecraft player skin
        if (alertSkinTexture != null) {
            int tint = (Math.round(255 * alpha) << 24) | 0x00FFFFFF;

            // Face layer
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    alertSkinTexture,
                    headX, headY,
                    8, 8,
                    headSize, headSize,
                    8, 8,
                    64, 64,
                    tint
            );

            // Hat / outer head layer
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    alertSkinTexture,
                    headX, headY,
                    40, 8,
                    headSize, headSize,
                    8, 8,
                    64, 64,
                    tint
            );
        }

        String title = alertName + " detected nearby.";
        String subtitle = alertReason;

        int titleColor =
                (Math.round(255 * alpha) << 24) | 0x00FF5555;

        int subtitleColor =
                (Math.round(220 * alpha) << 24) | 0x00FFFFFF;

        graphics.text(
                client.font,
                Component.literal(title),
                (width - client.font.width(title)) / 2,
                headY + headSize + 18,
                titleColor,
                true
        );

        graphics.text(
                client.font,
                Component.literal(subtitle),
                (width - client.font.width(subtitle)) / 2,
                headY + headSize + 34,
                subtitleColor,
                true
        );
    }
}
