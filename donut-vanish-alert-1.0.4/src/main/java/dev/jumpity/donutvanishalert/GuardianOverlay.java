package dev.jumpity.donutvanishalert;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class GuardianOverlay {
    private static List<String> nearbyPlayers = List.of();

    private GuardianOverlay() {}

    public static void setNearbyPlayers(List<String> players) {
        nearbyPlayers = new ArrayList<>(players);
    }

    // This HUD element is only the optional compact player list.
    // The Guardian head, tracer and labels are rendered in the 3D world.
    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!VanishAlertConfig.showNearbyList || nearbyPlayers.isEmpty()) return;

        Minecraft client = Minecraft.getInstance();
        int width = graphics.guiWidth();
        int panelWidth = 164;
        int lineHeight = 12;
        int rows = Math.min(nearbyPlayers.size(), 16);
        int panelHeight = 25 + rows * lineHeight + (nearbyPlayers.size() > rows ? lineHeight : 0);
        int left = width - panelWidth - 8;
        int top = 8;

        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xB0101018);
        graphics.fill(left, top, left + panelWidth, top + 2, 0xFF579BFF);
        graphics.text(client.font, Component.literal("Players in range: " + nearbyPlayers.size()),
                left + 7, top + 8, 0xFFBFC7D5, true);

        for (int i = 0; i < rows; i++) {
            graphics.text(client.font, Component.literal(nearbyPlayers.get(i)),
                    left + 7, top + 21 + i * lineHeight, 0xFFFFFFFF, true);
        }
        if (nearbyPlayers.size() > rows) {
            graphics.text(client.font, Component.literal("+" + (nearbyPlayers.size() - rows) + " more"),
                    left + 7, top + 21 + rows * lineHeight, 0xFFAAAAAA, true);
        }
    }
}
