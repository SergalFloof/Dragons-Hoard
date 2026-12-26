
package dragonshoard.core.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.core.client.BuildCraftLaserManager;
import dragonshoard.core.client.render.DetachedRenderer.IDetachedRenderer;
import dragonshoard.core.client.render.laser.LaserData_BC8;
import dragonshoard.core.client.render.laser.LaserRenderer_BC8;
import dragonshoard.core.marker.PathCache;
import dragonshoard.core.marker.PathConnection;
import dragonshoard.core.marker.PathSubCache;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(
        modid = "dragons_hoard",
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class RenderMarkerPath implements IDetachedRenderer {

    private static final double RENDER_SCALE = 1.0D / 16.05D;
    private static final double END_OFFSET = 0.125D;

    public static final RenderMarkerPath INSTANCE =
            new RenderMarkerPath();

    private RenderMarkerPath() {
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            DetachedRenderer.INSTANCE.addRenderer(
                    DetachedRenderer.RenderMatrixType.FROM_WORLD_ORIGIN,
                    INSTANCE
            );
            DetachedRenderer.INSTANCE.addRenderer(
                    DetachedRenderer.RenderMatrixType.FROM_WORLD_ORIGIN,
                    RenderMarkerVolume.INSTANCE
            );
            DetachedRenderer.INSTANCE.addRenderer(
                    DetachedRenderer.RenderMatrixType.FROM_WORLD_ORIGIN,
                    RenderVolumeBoxes.INSTANCE
            );
        });
    }

    @Override
    public void render(
            Player player,
            float partialTicks,
            com.mojang.blaze3d.vertex.PoseStack poseStack,
            MultiBufferSource bufferSource
    ) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null) {
            return;
        }

        PathSubCache cache =
                PathCache.INSTANCE.getSubCache(minecraft.level);

        VertexConsumer consumer =
                bufferSource.getBuffer(RenderType.translucent());

        for (PathConnection connection : cache.getConnections()) {
            renderConnection(connection, consumer, poseStack.last());
        }
    }

    private static void renderConnection(
            PathConnection connection,
            VertexConsumer consumer,
            com.mojang.blaze3d.vertex.PoseStack.Pose pose
    ) {
        var positions = connection.getMarkerPositions();

        if (positions.size() < 2) {
            return;
        }

        for (int i = 0; i < positions.size() - 1; i++) {
            Vec3 from = Vec3.atCenterOf(positions.get(i));
            Vec3 to = Vec3.atCenterOf(positions.get(i + 1));

            renderLaser(from, to, consumer, pose);
        }
    }

    private static void renderLaser(
            Vec3 from,
            Vec3 to,
            VertexConsumer consumer,
            com.mojang.blaze3d.vertex.PoseStack.Pose pose
    ) {
        Vec3 direction = to.subtract(from).normalize();

        Vec3 start = from.add(
                direction.scale(END_OFFSET)
        );

        Vec3 end = to.subtract(
                direction.scale(END_OFFSET)
        );

        LaserData_BC8 data = new LaserData_BC8(
                BuildCraftLaserManager.MARKER_PATH_CONNECTED,
                start,
                end,
                RENDER_SCALE
        );

        LaserRenderer_BC8.renderLaserDynamic(data, consumer, pose);
    }
}
