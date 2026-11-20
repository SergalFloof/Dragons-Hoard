package dragonshoard.forestry.core.utils;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityItemRenderer {

    private long lastTick;

    @OnlyIn(Dist.CLIENT)
    public void renderInWorld(ItemStack itemStack, Level level, double x, double y, double z) {
        if (itemStack.isEmpty() || level == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        ItemEntity dummyEntityItem = new ItemEntity(
                level,
                x,
                y,
                z,
                itemStack.copy()
        );

        long worldTime = level.getGameTime();
        if (worldTime != lastTick) {
            lastTick = worldTime;
            dummyEntityItem.tick();
        }

        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();
        PoseStack poseStack = new PoseStack();
        MultiBufferSource.BufferSource bufferSource =
                minecraft.renderBuffers().bufferSource();

        int packedLight = dispatcher.getPackedLightCoords(dummyEntityItem, 0.0F);

        dispatcher.render(
                dummyEntityItem,
                x,
                y,
                z,
                0.0F,
                0.0F,
                poseStack,
                bufferSource,
                packedLight
        );

        bufferSource.endBatch();
    }
}