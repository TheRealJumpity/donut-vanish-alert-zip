package dev.jumpity.donutvanishalert;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DonutVanishAlertClient implements ClientModInitializer {
    public static final String MOD_ID = "donutvanishalert";
    public static final Logger LOGGER = LoggerFactory.getLogger("[AxOO] Client");
    private static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        VanishAlertConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.donutvanishalert.menu",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_K,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            VanishDetector.tick(client);
            while (menuKey.consumeClick()) client.gui.setScreen(new VanishAlertScreen());
        });

        // Submit the detected players' enlarged skin heads and blue tracers in world space.
        LevelRenderEvents.COLLECT_SUBMITS.register(WorldSpaceGuardianRenderer::render);

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(MOD_ID, "nearby_players"),
                GuardianOverlay::render
        );

        LOGGER.info("[AxOO] Client loaded with player-skin Guardian visuals and the Elder Guardian curse sound.");
    }
}
