package dragonshoard.core.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.core.client.BuildCraftLaserManager;
import dragonshoard.core.client.render.DetachedRenderer.IDetachedRenderer;
import dragonshoard.core.client.render.laser.LaserBoxRenderer;
import dragonshoard.core.marker.volume.Addon;
import dragonshoard.core.marker.volume.ClientVolumeBoxes;
import dragonshoard.core.marker.volume.IFastAddonRenderer;
import dragonshoard.core.marker.volume.Lock;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class RenderVolumeBoxes implements IDetachedRenderer {

    public static final RenderVolumeBoxes INSTANCE =
            new RenderVolumeBoxes();

    private RenderVolumeBoxes() {
    }

    @Override
    @SuppressWarnings("unchecked")
    public void render(
            Player player,
            float partialTicks,
            com.mojang.blaze3d.vertex.PoseStack poseStack,
            MultiBufferSource bufferSource
    ) {
        VertexConsumer consumer =
                bufferSource.getBuffer(RenderType.translucent());

        ClientVolumeBoxes.INSTANCE.volumeBoxes.forEach(volumeBox -> {
            var type = volumeBox.isEditingBy(player)
                    ? BuildCraftLaserManager.MARKER_VOLUME_SIGNAL
                    : volumeBox.getLockTargetsStream()
                            .filter(Lock.Target.TargetUsedByMachine.class::isInstance)
                            .map(Lock.Target.TargetUsedByMachine.class::cast)
                            .map(target -> target.type)
                            .map(Lock.Target.TargetUsedByMachine.EnumType::getLaserType)
                            .findFirst()
                            .orElse(BuildCraftLaserManager.MARKER_VOLUME_CONNECTED);

            LaserBoxRenderer.renderLaserBoxDynamic(
                    volumeBox.box,
                    type,
                    consumer,
                    false
            );

            for (Addon addon : volumeBox.addons.values()) {
                IFastAddonRenderer<Addon> renderer =
                        (IFastAddonRenderer<Addon>) addon.getRenderer();

                renderer.renderAddonFast(
                        addon,
                        player,
                        partialTicks,
                        consumer
                );
            }
        });
    }
}