package dev.jumpity.donutvanishalert;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;

/**
 * Replaces the vanilla Elder Guardian apparition visually with the detected
 * player's skin face. Its transform and fade follow the vanilla apparition:
 * camera-relative, in front of the camera, rotating and fading over 30 ticks.
 */
public final class WorldSpaceGuardianRenderer {
    private static final long EFFECT_DURATION_MS = 1500L;

    private static volatile Identifier activeSkin;
    private static volatile long effectStartedAt;

    private WorldSpaceGuardianRenderer() {}

    public static void trigger(Identifier skin) {
        if (skin == null) {
            clear();
            return;
        }

        activeSkin = skin;
        effectStartedAt = Util.getMillis();
    }

    public static void clear() {
        activeSkin = null;
        effectStartedAt = 0L;
    }

    public static void render(LevelRenderContext context) {
        if (!VanishAlertConfig.enabled) {
            clear();
            return;
        }

        Identifier skin = activeSkin;
        if (skin == null) return;

        CameraRenderState camera = context.levelState().cameraRenderState;
        if (camera == null || !camera.initialized) return;

        long elapsed = Util.getMillis() - effectStartedAt;
        float ageScale = Math.max(0.0F, Math.min(1.0F, elapsed / (float) EFFECT_DURATION_MS));
        if (ageScale >= 1.0F) {
            clear();
            return;
        }

        // These values reproduce the vanilla Elder Guardian apparition's
        // camera-relative rotation, scale, placement, and 30-tick fade.
        float alpha = 0.05F + 0.5F * (float) Math.sin(ageScale * Math.PI);
        int alphaByte = Math.max(0, Math.min(255, Math.round(alpha * 255.0F)));

        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(camera.orientation);
        poseStack.mulPose(Axis.XP.rotationDegrees(60.0F - 150.0F * ageScale));
        poseStack.scale(0.42553192F, -0.42553192F, -0.42553192F);
        poseStack.translate(0.0F, -0.56F, 3.5F);

        SubmitNodeCollector collector = context.submitNodeCollector();
        collector.submitCustomGeometry(
                poseStack,
                RenderTypes.entityTranslucent(skin),
                (pose, buffer) -> {
                    // The face occupies the same central apparition area.
                    drawFace(pose, buffer, -1.25F, -1.25F, 1.25F, 1.25F,
                            0.0F, 8.0F / 64.0F, 8.0F / 64.0F,
                            16.0F / 64.0F, 16.0F / 64.0F, alphaByte);

                    // Player skin hat layer, drawn just in front of the face.
                    drawFace(pose, buffer, -1.25F, -1.25F, 1.25F, 1.25F,
                            0.01F, 40.0F / 64.0F, 8.0F / 64.0F,
                            48.0F / 64.0F, 16.0F / 64.0F, alphaByte);
                }
        );
    }

    private static void drawFace(PoseStack.Pose pose,
                                 com.mojang.blaze3d.vertex.VertexConsumer buffer,
                                 float left, float bottom, float right, float top,
                                 float z, float u0, float v0, float u1, float v1,
                                 int alpha) {
        vertex(pose, buffer, left, bottom, z, u0, v1, alpha);
        vertex(pose, buffer, right, bottom, z, u1, v1, alpha);
        vertex(pose, buffer, right, top, z, u1, v0, alpha);
        vertex(pose, buffer, left, top, z, u0, v0, alpha);
    }

    private static void vertex(PoseStack.Pose pose,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               float x, float y, float z, float u, float v, int alpha) {
        buffer.addVertex(pose, x, y, z)
                .setColor(255, 255, 255, alpha)
                .setUv(u, v)
                .setUv1(0, 0)
                .setUv2(240, 240)
                .setNormal(pose, 0.0F, 0.0F, 1.0F);
    }
}
