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
    public static List<String> ignoredPlayers = new ArrayList<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH =
            FabricLoader.getInstance().getConfigDir().resolve("donut_vanish_alert.json");

    private VanishAlertConfig() {
    }

    private static final class Data {
        boolean enabled = true;
        double radius = 32.0;
        int cooldownSeconds = 10;
        boolean alertOnInvisibleFlag = true;
        boolean announceInChat = true;
        List<String> ignoredPlayers = new ArrayList<>();
    }

    public static void load() {
        try {
            if (Files.exists(PATH)) {
                Data data = GSON.fromJson(Files.readString(PATH), Data.class);
                if (data != null) {
                    enabled = data.enabled;
                    radius = Math.max(4.0, data.radius);
                    cooldownSeconds = Math.max(1, data.cooldownSeconds);
                    alertOnInvisibleFlag = data.alertOnInvisibleFlag;
                    announceInChat = data.announceInChat;
                    ignoredPlayers = data.ignoredPlayers == null
                            ? new ArrayList<>()
                            : data.ignoredPlayers;
                }
            }
        } catch (Exception exception) {
            DonutVanishAlertClient.LOGGER.warn(
                    "Could not read config; using defaults.", exception
            );
        }
        save();
    }

    public static void save() {
        try {
            Data data = new Data();
            data.enabled = enabled;
            data.radius = radius;
            data.cooldownSeconds = cooldownSeconds;
            data.alertOnInvisibleFlag = alertOnInvisibleFlag;
            data.announceInChat = announceInChat;
            data.ignoredPlayers = ignoredPlayers;

            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(data));
        } catch (IOException exception) {
            DonutVanishAlertClient.LOGGER.warn("Could not save config.", exception);
        }
    }

    public static boolean isIgnored(String name) {
        if (name == null) {
            return false;
        }
        for (String ignored : ignoredPlayers) {
            if (ignored != null && ignored.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }
}
