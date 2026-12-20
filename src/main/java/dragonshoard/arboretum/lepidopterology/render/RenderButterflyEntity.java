
package dragonshoard.arboretum.lepidopterology.render;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

import com.mojang.blaze3d.vertex.PoseStack;

import dragonshoard.arboretum.lepidopterology.entities.EntityButterfly;

public class RenderButterflyEntity extends MobRenderer<EntityButterfly, ModelButterfly> {

    public RenderButterflyEntity(Context context) {
        super(context, new ModelButterfly(context.bakeLayer(ModelButterfly.LAYER_LOCATION)), 0.25F);
    }

    @Override
    public void render(
            EntityButterfly entity,
            float entityYaw,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight
    ) {
        if (!entity.isRenderable()) {
            return;
        }

        model.setScale(entity.getSize());
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityButterfly entity) {
        return entity.getTexture();
    }

    @Override
    protected float getBob(EntityButterfly entity, float partialTick) {
        return entity.getWingFlap(partialTick);
    }
}
