package dev.jumpity.donutvanishalert;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class VanishDetector {
    private static final long SCAN_INTERVAL_MS = 250L;
    // A 4 x 4 chunk area is 64 x 64 blocks, centered on the local player.
    private static final double HALF_AREA_BLOCKS = 32.0;
    private static long lastScan;
    private static final Map<UUID, String> nearbyPlayers = new LinkedHashMap<>();

    private VanishDetector() {
    }

    public static void tick(Minecraft client) {
        if (!VanishAlertConfig.enabled) {
            nearbyPlayers.clear();
            GuardianOverlay.setNearbyPlayers(List.of());
            return;
        }

        long now = Util.getMillis();
        if (now - lastScan < SCAN_INTERVAL_MS) {
            return;
        }
        lastScan = now;

        LocalPlayer localPlayer = client.player;
        if (localPlayer == null || client.level == null) {
            nearbyPlayers.clear();
            GuardianOverlay.setNearbyPlayers(List.of());
            return;
        }

        Map<UUID, String> currentPlayers = new LinkedHashMap<>();
        for (AbstractClientPlayer player : client.level.players()) {
            if (player == localPlayer) {
                continue;
            }

            double dx = Math.abs(player.getX() - localPlayer.getX());
            double dz = Math.abs(player.getZ() - localPlayer.getZ());
            if (dx > HALF_AREA_BLOCKS || dz > HALF_AREA_BLOCKS) {
                continue;
            }

            String name = player.getName().getString();
            if (VanishAlertConfig.isIgnored(name)) {
                continue;
            }

            currentPlayers.put(player.getUUID(), name);
        }

        // Alert only when a player first enters the area; keep every nearby player in the HUD list.
        for (Map.Entry<UUID, String> entry : currentPlayers.entrySet()) {
            if (!nearbyPlayers.containsKey(entry.getKey())) {
                alert(client, entry.getValue());
            }
        }

        nearbyPlayers.clear();
        nearbyPlayers.putAll(currentPlayers);
        GuardianOverlay.setNearbyPlayers(new ArrayList<>(nearbyPlayers.values()));
    }

    public static void triggerTestAlert(Minecraft client) {
        if (client.player != null) {
            alert(client, "Test player");
        }
    }

    private static void alert(Minecraft client, String name) {
        client.execute(() -> {
            GuardianOverlay.begin(name, "player detected nearby");

            if (VanishAlertConfig.announceInChat && client.player != null) {
                client.player.sendSystemMessage(
                        Component.literal("[Donut Vanish Alert] Nearby player: " + name)
                );
            }

            DonutVanishAlertClient.LOGGER.info("Nearby player detected: {}", name);
        });
    }
}
