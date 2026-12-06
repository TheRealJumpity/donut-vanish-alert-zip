package dev.jumpity.donutvanishalert;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class VanishDetector {
    private static final long SCAN_INTERVAL_MS = 250L;
    private static long lastScan;
    private static final Map<UUID, String> nearbyPlayers = new LinkedHashMap<>();
    private static final Map<UUID, Long> lastAlert = new LinkedHashMap<>();

    private VanishDetector() {}

    public static void tick(Minecraft client) {
        if (!VanishAlertConfig.enabled) {
            nearbyPlayers.clear(); GuardianOverlay.setNearbyPlayers(List.of()); return;
        }
        long now = Util.getMillis();
        if (now - lastScan < SCAN_INTERVAL_MS) return;
        lastScan = now;
        LocalPlayer local = client.player;
        if (local == null || client.level == null) {
            nearbyPlayers.clear(); GuardianOverlay.setNearbyPlayers(List.of()); return;
        }

        Map<UUID, AbstractClientPlayer> current = new LinkedHashMap<>();
        double radius = VanishAlertConfig.radius;
        for (AbstractClientPlayer player : client.level.players()) {
            if (player == local) continue;
            double dx = player.getX() - local.getX();
            double dz = player.getZ() - local.getZ();
            if (dx * dx + dz * dz > radius * radius) continue;
            String name = player.getName().getString();
            if (VanishAlertConfig.isIgnored(name)) continue;
            current.put(player.getUUID(), player);
        }

        for (Map.Entry<UUID, AbstractClientPlayer> entry : current.entrySet()) {
            UUID id = entry.getKey();
            long last = lastAlert.getOrDefault(id, Long.MIN_VALUE / 2);
            boolean entered = !nearbyPlayers.containsKey(id);
            boolean cooldownPassed = now - last >= VanishAlertConfig.cooldownSeconds * 1000L;
            if (entered && cooldownPassed) alert(client, entry.getValue());
        }

        nearbyPlayers.clear();
        for (Map.Entry<UUID, AbstractClientPlayer> entry : current.entrySet()) {
            nearbyPlayers.put(entry.getKey(), entry.getValue().getName().getString());
        }
        GuardianOverlay.setNearbyPlayers(VanishAlertConfig.showNearbyList
                ? new ArrayList<>(nearbyPlayers.values()) : List.of());
        lastAlert.entrySet().removeIf(e -> now - e.getValue() > 300_000L);
    }

    public static void triggerTestAlert(Minecraft client) {
        if (client.player != null) alert(client, "Test player", null, "test alert");
    }

    private static void alert(Minecraft client, AbstractClientPlayer player) {
        Identifier skin = player.getSkin().body().texturePath();
        String reason = player.isInvisible() && VanishAlertConfig.alertOnInvisibleFlag
                ? "invisible player detected" : "player detected nearby";
        alert(client, player.getName().getString(), skin, reason);
        lastAlert.put(player.getUUID(), Util.getMillis());
    }

    private static void alert(Minecraft client, String name, Identifier skin, String reason) {
        client.execute(() -> {
            GuardianOverlay.begin(name, reason, skin);
            if (VanishAlertConfig.announceInChat && client.player != null) {
                String message = format(VanishAlertConfig.chatTemplate, name, reason);
                client.player.sendSystemMessage(Component.literal(message));
            }
            DonutVanishAlertClient.LOGGER.info("Nearby player detected: {} ({})", name, reason);
        });
    }

    static String format(String template, String player, String reason) {
        return template.replace("{player}", player).replace("{reason}", reason);
    }
}
