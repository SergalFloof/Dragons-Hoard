
package dragonshoard.forestry.storage.models;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.core.models.BlankModel;
import dragonshoard.forestry.core.models.TRSRBakedModel;

@OnlyIn(Dist.CLIENT)
public class ModelCrateBaked extends BlankModel {

    private static final float CONTENT_RENDER_OFFSET_X = 1.0F / 16.0F;
    private static final float CONTENT_RENDER_OFFSET_Z = 1.0F / 128.0F;
    private static final float CONTENT_RENDER_BLOCK_Z_SCALE =
            1.0F / 16.0F + (2.0F * CONTENT_RENDER_OFFSET_Z);

    private ContentModel contentModel;

    ModelCrateBaked(List<BakedQuad> quads) {
        this.contentModel = new ContentModel(quads);
    }

    ModelCrateBaked(List<BakedQuad> quads, ItemStack content) {
        this.contentModel = new RawContentModel(quads, content);
    }

    @Override
    public List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            RandomSource random) {

        if (side != null) {
            return List.of();
        }

        if (contentModel.hasBakedModel()) {
            contentModel = contentModel.bake();
        }

        return contentModel.getQuads();
    }

    private class ContentModel {

        final List<BakedQuad> quads;

        private ContentModel(List<BakedQuad> quads) {
            this.quads = new ArrayList<>(quads);
        }

        public List<BakedQuad> getQuads() {
            return quads;
        }

        public ContentModel bake() {
            return this;
        }

        public boolean hasBakedModel() {
            return false;
        }
    }

    private class RawContentModel extends ContentModel {

        private final ItemStack content;

        private RawContentModel(List<BakedQuad> quads, ItemStack content) {
            super(quads);
            this.content = content.copy();
        }

        @Override
        public ContentModel bake() {
            if (!content.isEmpty()) {
                BakedModel bakedModel = Minecraft.getInstance()
                        .getItemRenderer()
                        .getModel(content, null, null, 0);

                PoseStack poseStack = new PoseStack();

                BakedModel guiModel = bakedModel.applyTransform(
                        ItemDisplayContext.GUI,
                        poseStack,
                        false
                );

                if (content.getItem() instanceof BlockItem) {
                    Transformation frontTransform = createTransformation(
                            -CONTENT_RENDER_OFFSET_X,
                            0.0F,
                            0.0F,
                            0.5F,
                            0.5F,
                            CONTENT_RENDER_BLOCK_Z_SCALE,
                            0.0F
                    );

                    TRSRBakedModel frontModel =
                            new TRSRBakedModel(guiModel, frontTransform);

                    quads.addAll(frontModel.getQuads(null, null, RandomSource.create(0L)));

                } else {
                    Transformation frontTransform = createTransformation(
                            -CONTENT_RENDER_OFFSET_X,
                            0.0F,
                            CONTENT_RENDER_OFFSET_Z,
                            0.5F,
                            0.5F,
                            1.0F,
                            0.0F
                    );

                    TRSRBakedModel frontModel =
                            new TRSRBakedModel(guiModel, frontTransform);

                    quads.addAll(frontModel.getQuads(null, null, RandomSource.create(0L)));

                    Transformation backTransform = createTransformation(
                            -CONTENT_RENDER_OFFSET_X,
                            0.0F,
                            -CONTENT_RENDER_OFFSET_Z,
                            0.5F,
                            0.5F,
                            1.0F,
                            (float) Math.PI
                    );

                    TRSRBakedModel backModel =
                            new TRSRBakedModel(guiModel, backTransform);

                    quads.addAll(backModel.getQuads(null, null, RandomSource.create(0L)));
                }
            }

            return new ContentModel(quads);
        }

        @Override
        public boolean hasBakedModel() {
            return true;
        }
    }

    private static Transformation createTransformation(
            float x,
            float y,
            float z,
            float scaleX,
            float scaleY,
            float scaleZ,
            float rotationY) {

        Quaternionf rotation = new Quaternionf().rotationYXZ(rotationY, 0.0F, 0.0F);

        Matrix4f matrix = new Matrix4f()
                .translate(0.5F, 0.5F, 0.5F)
                .translate(x, y, z)
                .rotate(rotation)
                .scale(scaleX, scaleY, scaleZ)
                .translate(-0.5F, -0.5F, -0.5F);

        return new Transformation(matrix);
    }
}
