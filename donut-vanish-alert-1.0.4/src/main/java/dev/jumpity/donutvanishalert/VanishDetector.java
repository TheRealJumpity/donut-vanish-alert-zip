package dev.jumpity.donutvanishalert;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.ChatFormatting;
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
            nearbyPlayers.clear();
            WorldSpaceGuardianRenderer.setTargets(List.of());
            GuardianOverlay.setNearbyPlayers(List.of());
            return;
        }

        long now = Util.getMillis();
        if (now - lastScan < SCAN_INTERVAL_MS) return;
        lastScan = now;

        LocalPlayer local = client.player;
        if (local == null || client.level == null) {
            nearbyPlayers.clear();
            WorldSpaceGuardianRenderer.setTargets(List.of());
            GuardianOverlay.setNearbyPlayers(List.of());
            return;
        }

        Map<UUID, AbstractClientPlayer> current = new LinkedHashMap<>();
        double halfWidth = VanishAlertConfig.radius;

        for (AbstractClientPlayer player : client.level.players()) {
            if (player == local) continue;

            double dx = Math.abs(player.getX() - local.getX());
            double dz = Math.abs(player.getZ() - local.getZ());
            if (dx > halfWidth || dz > halfWidth) continue;

            String name = player.getName().getString();
            if (VanishAlertConfig.isIgnored(name)) continue;
            current.put(player.getUUID(), player);
        }

        // Feed the live player skin textures and positions to the world-space head renderer.
        List<WorldSpaceGuardianRenderer.Target> guardianTargets = new ArrayList<>();
        for (AbstractClientPlayer player : current.values()) {
            var skin = player.getSkin();
            var skinTexture = skin == null || skin.body() == null ? null : skin.body().texturePath();
            guardianTargets.add(new WorldSpaceGuardianRenderer.Target(
                    player.getName().getString(),
                    player.getX(), player.getY(), player.getZ(),
                    skinTexture
            ));
        }
        WorldSpaceGuardianRenderer.setTargets(guardianTargets);

        // Trigger the configured alert only on area entry, independent of gamemode.
        for (Map.Entry<UUID, AbstractClientPlayer> entry : current.entrySet()) {
            UUID id = entry.getKey();
            boolean entered = !nearbyPlayers.containsKey(id);
            long last = lastAlert.getOrDefault(id, Long.MIN_VALUE / 2);
            boolean cooldownPassed = now - last >= VanishAlertConfig.cooldownSeconds * 1000L;
            if (entered && cooldownPassed) alert(client, entry.getValue());
        }

        nearbyPlayers.clear();
        for (Map.Entry<UUID, AbstractClientPlayer> entry : current.entrySet()) {
            AbstractClientPlayer player = entry.getValue();
            nearbyPlayers.put(entry.getKey(), player.getName().getString());
        }

        GuardianOverlay.setNearbyPlayers(VanishAlertConfig.showNearbyList
                ? new ArrayList<>(nearbyPlayers.values()) : List.of());
        lastAlert.entrySet().removeIf(entry -> now - entry.getValue() > 300_000L);
    }

    public static void triggerTestAlert(Minecraft client) {
        if (client.player != null) {
            alert(client, "Test player", "test alert");
        }
    }

    private static void alert(Minecraft client, AbstractClientPlayer player) {
        String reason = player.isInvisible() && VanishAlertConfig.alertOnInvisibleFlag
                ? "invisible player detected" : "player entered detection area";
        alert(client, player.getName().getString(), reason);
        lastAlert.put(player.getUUID(), Util.getMillis());
    }

    private static void alert(Minecraft client, String name, String reason) {
        client.execute(() -> {
            if (VanishAlertConfig.announceInChat && client.player != null) {
                String message = format(VanishAlertConfig.chatTemplate, name, reason);
                client.player.sendSystemMessage(Component.literal(message));
            }
            if (client.player != null) {
                // Local HUD title/subtitle: this is visual-only and sends no chat command.
                client.gui.hud.setTimes(10, Math.max(1, VanishAlertConfig.alertDurationSeconds) * 20, 10);
                client.gui.hud.setTitle(Component.literal(name).withStyle(ChatFormatting.RED));
                client.gui.hud.setSubtitle(Component.literal("is watching you.").withStyle(ChatFormatting.RED));
                // Keep the vanilla Elder Guardian curse sound, without spawning its apparition.
                client.player.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 1.0F, 1.0F);
            }
            DonutVanishAlertClient.LOGGER.info("Player entered Guardian range: {} ({})", name, reason);
        });
    }

    static String format(String template, String player, String reason) {
        return template.replace("{player}", player).replace("{reason}", reason);
    }
}
