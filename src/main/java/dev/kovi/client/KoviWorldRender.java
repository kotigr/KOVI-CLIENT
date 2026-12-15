package dev.kovi.client;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * World-space visual effects for KOVI CLIENT.
 */
public final class KoviWorldRender {
    private KoviWorldRender() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(KoviWorldRender::renderTracers);
    }

    private static void renderTracers(WorldRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (!KoviModules.tracers || client.player == null || client.level == null) {
            return;
        }

        if (context.consumers() == null) {
            return;
        }

        Vec3 camera = client.gameRenderer.getMainCamera().position();
        double startY = client.player.getEyeY() - camera.y;
        PoseStack.Pose pose = context.matrices().last();
        VertexConsumer lines = context.consumers().getBuffer(RenderTypes.lines());

        for (Player target : client.level.players()) {
            if (target == client.player || !target.isAlive() || target.isSpectator()) {
                continue;
            }

            Vec3 targetPos = target.position().add(0.0, target.getBbHeight() * 0.55, 0.0);
            float x = (float) (targetPos.x - camera.x);
            float y = (float) (targetPos.y - camera.y);
            float z = (float) (targetPos.z - camera.z);

            lines.addVertex(pose, 0.0F, (float) startY, 0.0F)
                    .setColor(145, 128, 255, 220)
                    .setNormal(pose, 0.0F, 1.0F, 0.0F);
            lines.addVertex(pose, x, y, z)
                    .setColor(83, 205, 255, 220)
                    .setNormal(pose, 0.0F, 1.0F, 0.0F);
        }
    }
}
