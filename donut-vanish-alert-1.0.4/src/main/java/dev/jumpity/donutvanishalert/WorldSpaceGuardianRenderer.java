package dev.jumpity.donutvanishalert;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class WorldSpaceGuardianRenderer {
    private static final List<Target> TARGETS = new CopyOnWriteArrayList<>();
    private static final int FULL_BRIGHT = 0x00F000F0;

    private WorldSpaceGuardianRenderer() {}

    public record Target(String name, double x, double y, double z, Identifier skin) {}

    public static void setTargets(List<Target> targets) {
        TARGETS.clear();
        TARGETS.addAll(targets);
    }

    public static void render(LevelRenderContext context) {
        if (!VanishAlertConfig.enabled || TARGETS.isEmpty()) return;

        CameraRenderState camera = context.levelState().cameraRenderState;
        if (camera == null || !camera.initialized) return;

        Vec3 cameraPos = camera.pos;
        SubmitNodeCollector collector = context.submitNodeCollector();

        for (Target target : TARGETS) {
            if (target.skin() == null) continue;

            double dx = target.x() - cameraPos.x;
            double dy = target.y() - cameraPos.y;
            double dz = target.z() - cameraPos.z;
            double distanceSq = dx * dx + dy * dy + dz * dz;
            if (distanceSq > 96.0 * 96.0) continue;

            float distance = (float) Math.sqrt(distanceSq);
            float size = Math.max(1.0F, Math.min(2.5F, 0.85F + distance * 0.075F));
            float pulse = 1.0F + 0.025F * (float) Math.sin(System.nanoTime() / 180_000_000.0);
            size *= pulse;

            // Camera-relative billboard, anchored above the actual player's head.
            PoseStack headPose = new PoseStack();
            headPose.translate(dx, dy + 2.25, dz);
            headPose.mulPose(camera.orientation);
            headPose.scale(size, size, size);

            collector.submitCustomGeometry(
                    headPose,
                    RenderTypes.entityCutout(target.skin()),
                    (pose, buffer) -> {
                        drawSkinFace(pose, buffer, 8.0F / 64.0F, 8.0F / 64.0F,
                                16.0F / 64.0F, 16.0F / 64.0F);
                        // Outer hat layer, drawn over the face exactly like the skin model.
                        drawSkinFace(pose, buffer, 40.0F / 64.0F, 8.0F / 64.0F,
                                48.0F / 64.0F, 16.0F / 64.0F);
                    }
            );

            // A thin blue world-space tracer joins the floating face to the player.
            PoseStack tracerPose = new PoseStack();
            tracerPose.translate(dx, dy + 0.15, dz);
            collector.submitCustomGeometry(
                    tracerPose,
                    RenderTypes.LINES,
                    (pose, buffer) -> {
                        buffer.addVertex(pose, 0.0F, 0.0F, 0.0F)
                                .setColor(55, 145, 255, 245)
                                .setNormal(pose, 0.0F, 1.0F, 0.0F)
                                .setLineWidth(2.0F);
                        buffer.addVertex(pose, 0.0F, 2.1F, 0.0F)
                                .setColor(55, 145, 255, 245)
                                .setNormal(pose, 0.0F, 1.0F, 0.0F)
                                .setLineWidth(2.0F);
                    }
            );

            // Both labels are submitted as world nameplates, not HUD text.
            PoseStack labelPose = new PoseStack();
            labelPose.translate(dx, dy + 3.15, dz);
            collector.submitNameTag(
                    labelPose, Vec3.ZERO, 0,
                    Component.literal(target.name()).withStyle(ChatFormatting.RED),
                    true, FULL_BRIGHT, camera
            );
            collector.submitNameTag(
                    labelPose, new Vec3(0.0, -0.28, 0.0), 0,
                    Component.literal("WATCHING YOU").withStyle(ChatFormatting.RED),
                    true, FULL_BRIGHT, camera
            );
        }
    }

    private static void drawSkinFace(PoseStack.Pose pose,
                                     com.mojang.blaze3d.vertex.VertexConsumer buffer,
                                     float u0, float v0, float u1, float v1) {
        vertex(pose, buffer, -0.5F, -0.5F, u0, v1);
        vertex(pose, buffer,  0.5F, -0.5F, u1, v1);
        vertex(pose, buffer,  0.5F,  0.5F, u1, v0);
        vertex(pose, buffer, -0.5F,  0.5F, u0, v0);
    }

    private static void vertex(PoseStack.Pose pose,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               float x, float y, float u, float v) {
        buffer.addVertex(pose, x, y, 0.0F)
                .setColor(-1)
                .setUv(u, v)
                .setUv1(0, 0)
                .setUv2(240, 240)
                .setNormal(pose, 0.0F, 0.0F, 1.0F);
    }
}
