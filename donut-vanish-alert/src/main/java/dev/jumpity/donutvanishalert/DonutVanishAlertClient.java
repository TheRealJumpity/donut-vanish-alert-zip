package dev.jumpity.donutvanishalert;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DonutVanishAlertClient implements ClientModInitializer {
    public static final String MOD_ID = "donutvanishalert";
    public static final Logger LOGGER = LoggerFactory.getLogger("Donut Vanish Alert");

    private static KeyMapping testKey;

    @Override
    public void onInitializeClient() {
        VanishAlertConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );

        testKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.donutvanishalert.test",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_K,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            VanishDetector.tick(client);
            while (testKey.consumeClick()) {
                VanishDetector.triggerTestAlert(client);
            }
        });

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(MOD_ID, "guardian_overlay"),
                GuardianOverlay::render
        );

        LOGGER.info("Donut Vanish Alert loaded.");
    }
}
