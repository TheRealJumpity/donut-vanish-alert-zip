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
        startMs = System.currentTimeMillis();
        alertName = playerName;
        alertReason = reason;
        alertSkinTexture = skinTexture;
    }

    public static void setNearbyPlayers(List<String> players) {
        nearbyPlayers = new ArrayList<>(players);
    }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();

        renderNearbyPanel(graphics, client, width);

        if (startMs == 0L) return;
        long duration = Math.max(1, VanishAlertConfig.alertDurationSeconds) * 1000L;
        long elapsed = System.currentTimeMillis() - startMs;
        if (elapsed >= duration) {
            startMs = 0L;
            alertSkinTexture = null;
            return;
        }

        float progress = elapsed / (float) duration;
        float fadeIn = easeOut(Math.min(1F, progress / 0.13F));
        float fadeOut = progress > 0.78F ? 1F - easeIn((progress - 0.78F) / 0.22F) : 1F;
        float alpha = Math.max(0F, Math.min(1F, fadeIn * fadeOut));
        float intro = easeOut(Math.min(1F, progress / 0.32F));
        float pulse = 1F + 0.055F * (float) Math.sin(progress * Math.PI * 7F);
        int centerX = width / 2;
        int centerY = height / 2 - 26;
        int headSize = Math.max(1, Math.round((24F + 76F * intro) * pulse));
        int headX = centerX - headSize / 2;
        int headY = centerY - headSize / 2;

        int shade = Math.round(150F * alpha);
        graphics.fill(0, 0, width, height, (shade << 24) | 0x00100818);

        // Expanding Guardian-style scan frame around the player's skin head.
        int ringSize = Math.round(54F + 76F * intro);
        int ringAlpha = Math.round(185F * alpha * (1F - progress * 0.25F));
        int ringColor = (ringAlpha << 24) | 0x005A9BFF;
        drawOutline(graphics, centerX - ringSize / 2, centerY - ringSize / 2,
                centerX + ringSize / 2, centerY + ringSize / 2, 2, ringColor);

        int framePad = 5;
        int frameAlpha = Math.round(230F * alpha);
        int frameColor = (frameAlpha << 24) | 0x001A1A2A;
        graphics.fill(headX - framePad, headY - framePad,
                headX + headSize + framePad, headY + headSize + framePad, frameColor);

        int accent = VanishAlertConfig.color(VanishAlertConfig.accentColor, 0xFFFF5555) & 0x00FFFFFF;
        int accentColor = (Math.round(255F * alpha) << 24) | accent;
        graphics.fill(headX - framePad, headY - framePad,
                headX + headSize + framePad, headY - framePad + 3, accentColor);
        graphics.fill(headX - framePad, headY + headSize + framePad - 3,
                headX + headSize + framePad, headY + headSize + framePad, accentColor);

        if (alertSkinTexture != null) {
            int tint = (Math.round(255F * alpha) << 24) | 0x00FFFFFF;
            graphics.blit(RenderPipelines.GUI_TEXTURED, alertSkinTexture,
                    headX, headY, 8, 8, headSize, headSize, 8, 8, 64, 64, tint);
            graphics.blit(RenderPipelines.GUI_TEXTURED, alertSkinTexture,
                    headX, headY, 40, 8, headSize, headSize, 8, 8, 64, 64, tint);
        }

        String header = "[AxOO] GUARDIAN ALERT";
        String title = VanishDetector.format(VanishAlertConfig.titleTemplate, alertName, alertReason);
        String subtitle = VanishDetector.format(VanishAlertConfig.subtitleTemplate, alertName, alertReason);
        int headerColor = (Math.round(255F * alpha) << 24) | 0xFF75AFFF;
        int titleColor = (Math.round(255F * alpha) << 24)
                | (VanishAlertConfig.color(VanishAlertConfig.titleColor, 0xFFFF5555) & 0x00FFFFFF);
        int subColor = (Math.round(230F * alpha) << 24)
                | (VanishAlertConfig.color(VanishAlertConfig.subtitleColor, 0xFFFFFFFF) & 0x00FFFFFF);

        graphics.centeredText(client.font, Component.literal(header), centerX, headY - 25, headerColor);
        graphics.centeredText(client.font, Component.literal(title), centerX,
                headY + headSize + 15, titleColor);
        graphics.centeredText(client.font, Component.literal(subtitle), centerX,
                headY + headSize + 29, subColor);
    }

    private static void renderNearbyPanel(GuiGraphicsExtractor graphics, Minecraft client, int width) {
        if (!VanishAlertConfig.showNearbyList || nearbyPlayers.isEmpty()) return;
        int panelWidth = 164;
        int lineHeight = 12;
        int rows = Math.min(nearbyPlayers.size(), 16);
        int panelHeight = 25 + rows * lineHeight + (nearbyPlayers.size() > rows ? lineHeight : 0);
        int left = width - panelWidth - 8;
        int top = 8;

        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xB0101018);
        graphics.fill(left, top, left + panelWidth, top + 2, 0xFF579BFF);
        graphics.text(client.font, Component.literal("[AxOO] GUARDIAN"),
                left + 7, top + 7, 0xFF8CB8FF, true);
        graphics.text(client.font, Component.literal("Players in range: " + nearbyPlayers.size()),
                left + 7, top + 18, 0xFFBFC7D5, true);

        for (int i = 0; i < rows; i++) {
            graphics.text(client.font, Component.literal(nearbyPlayers.get(i)),
                    left + 7, top + 31 + i * lineHeight, 0xFFFFFFFF, true);
        }
        if (nearbyPlayers.size() > rows) {
            graphics.text(client.font, Component.literal("+" + (nearbyPlayers.size() - rows) + " more"),
                    left + 7, top + 31 + rows * lineHeight, 0xFFAAAAAA, true);
        }
    }

    private static void drawOutline(GuiGraphicsExtractor graphics, int left, int top,
                                    int right, int bottom, int thickness, int color) {
        graphics.fill(left, top, right, top + thickness, color);
        graphics.fill(left, bottom - thickness, right, bottom, color);
        graphics.fill(left, top, left + thickness, bottom, color);
        graphics.fill(right - thickness, top, right, bottom, color);
    }

    private static float easeOut(float value) {
        float inverse = 1F - value;
        return 1F - inverse * inverse * inverse;
    }

    private static float easeIn(float value) {
        return value * value * value;
    }
}
