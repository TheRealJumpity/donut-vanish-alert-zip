package dev.jumpity.donutvanishalert;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class VanishAlertConfig {
    public static boolean enabled = true;
    public static double radius = 32.0;
    public static int cooldownSeconds = 10;
    public static boolean alertOnInvisibleFlag = true;
    public static boolean announceInChat = true;
    public static boolean showNearbyList = true;
    public static int alertDurationSeconds = 5;
    public static String titleTemplate = "{player} detected nearby.";
    public static String subtitleTemplate = "{reason}";
    public static String chatTemplate = "[Donut Vanish Alert] {player}: {reason}";
    public static String titleColor = "#FF5555";
    public static String subtitleColor = "#FFFFFF";
    public static String accentColor = "#FF5555";
    public static boolean purpleSkyEnabled = true;
    public static boolean purpleFogEnabled = true;
    public static String purpleSkyColor = "#9254D1";
    public static String purpleFogColor = "#694187";
    public static int purpleVisualStrength = 60;
    public static List<String> ignoredPlayers = new ArrayList<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("donut_vanish_alert.json");

    private static final class Data {
        boolean enabled = true;
        double radius = 32.0;
        int cooldownSeconds = 10;
        boolean alertOnInvisibleFlag = true;
        boolean announceInChat = true;
        boolean showNearbyList = true;
        int alertDurationSeconds = 5;
        String titleTemplate = "{player} detected nearby.";
        String subtitleTemplate = "{reason}";
        String chatTemplate = "[Donut Vanish Alert] {player}: {reason}";
        String titleColor = "#FF5555";
        String subtitleColor = "#FFFFFF";
        String accentColor = "#FF5555";
        boolean purpleSkyEnabled = true;
        boolean purpleFogEnabled = true;
        String purpleSkyColor = "#9254D1";
        String purpleFogColor = "#694187";
        int purpleVisualStrength = 60;
        List<String> ignoredPlayers = new ArrayList<>();
    }

    private VanishAlertConfig() {}

    public static void load() {
        try {
            if (Files.exists(PATH)) {
                Data d = GSON.fromJson(Files.readString(PATH), Data.class);
                if (d != null) {
                    enabled = d.enabled;
                    radius = clamp(d.radius, 4.0, 256.0);
                    cooldownSeconds = Math.max(1, d.cooldownSeconds);
                    alertOnInvisibleFlag = d.alertOnInvisibleFlag;
                    announceInChat = d.announceInChat;
                    showNearbyList = d.showNearbyList;
                    alertDurationSeconds = Math.max(1, Math.min(20, d.alertDurationSeconds));
                    titleTemplate = safe(d.titleTemplate, "{player} detected nearby.");
                    subtitleTemplate = safe(d.subtitleTemplate, "{reason}");
                    chatTemplate = safe(d.chatTemplate, "[Donut Vanish Alert] {player}: {reason}");
                    titleColor = safeColor(d.titleColor, "#FF5555");
                    subtitleColor = safeColor(d.subtitleColor, "#FFFFFF");
                    accentColor = safeColor(d.accentColor, "#FF5555");
                    purpleSkyEnabled = d.purpleSkyEnabled;
                    purpleFogEnabled = d.purpleFogEnabled;
                    purpleSkyColor = safeColor(d.purpleSkyColor, "#9254D1");
                    purpleFogColor = safeColor(d.purpleFogColor, "#694187");
                    purpleVisualStrength = Math.max(0, Math.min(100, d.purpleVisualStrength));
                    ignoredPlayers = d.ignoredPlayers == null ? new ArrayList<>() : d.ignoredPlayers;
                }
            }
        } catch (Exception e) {
            DonutVanishAlertClient.LOGGER.warn("Could not read config; using defaults.", e);
        }
        save();
    }

    public static void save() {
        try {
            Data d = new Data();
            d.enabled = enabled; d.radius = radius; d.cooldownSeconds = cooldownSeconds;
            d.alertOnInvisibleFlag = alertOnInvisibleFlag; d.announceInChat = announceInChat;
            d.showNearbyList = showNearbyList; d.alertDurationSeconds = alertDurationSeconds;
            d.titleTemplate = titleTemplate; d.subtitleTemplate = subtitleTemplate; d.chatTemplate = chatTemplate;
            d.titleColor = titleColor; d.subtitleColor = subtitleColor; d.accentColor = accentColor;
            d.purpleSkyEnabled = purpleSkyEnabled; d.purpleFogEnabled = purpleFogEnabled;
            d.purpleSkyColor = safeColor(purpleSkyColor, "#9254D1");
            d.purpleFogColor = safeColor(purpleFogColor, "#694187");
            d.purpleVisualStrength = Math.max(0, Math.min(100, purpleVisualStrength));
            d.ignoredPlayers = ignoredPlayers;
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(d));
        } catch (IOException e) {
            DonutVanishAlertClient.LOGGER.warn("Could not save config.", e);
        }
    }

    public static boolean isIgnored(String name) {
        if (name == null) return false;
        for (String ignored : ignoredPlayers) if (ignored != null && ignored.equalsIgnoreCase(name)) return true;
        return false;
    }

    public static int color(String value, int fallback) {
        try { return 0xFF000000 | Integer.parseInt(value.replace("#", ""), 16); }
        catch (Exception ignored) { return fallback; }
    }
    private static double clamp(double v, double min, double max) { return Math.max(min, Math.min(max, v)); }
    private static String safe(String s, String fallback) { return s == null ? fallback : s; }
    public static int applyColorTint(int original, String targetHex) {
        int target = color(targetHex, 0xFF9254D1);
        float strength = Math.max(0, Math.min(100, purpleVisualStrength)) / 100.0f;
        int r = blend((original >>> 16) & 255, (target >>> 16) & 255, strength);
        int g = blend((original >>> 8) & 255, (target >>> 8) & 255, strength);
        int b = blend(original & 255, target & 255, strength);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static int blend(int from, int to, float amount) {
        return Math.max(0, Math.min(255, Math.round(from + (to - from) * amount)));
    }

    public static String normalizeColor(String value, String fallback) {
        return safeColor(value, fallback);
    }

    private static String safeColor(String s, String fallback) {
        if (s == null || !s.matches("#?[0-9a-fA-F]{6}")) return fallback;
        return s.startsWith("#") ? s : "#" + s;
    }
}
