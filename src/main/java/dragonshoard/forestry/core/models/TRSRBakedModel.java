package dragonshoard.forestry.core.models;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.QuadTransformers;

@OnlyIn(Dist.CLIENT)
public class TRSRBakedModel implements BakedModel {

    protected final List<BakedQuad> general;
    protected final List<List<BakedQuad>> faces;
    protected final BakedModel original;

    public TRSRBakedModel(BakedModel original, float x, float y, float z, float scale) {
        this(original, createTransformation(x, y, z, 0, 0, 0, scale, scale, scale));
    }

    public TRSRBakedModel(
            BakedModel original,
            float x, float y, float z,
            float rotX, float rotY, float rotZ,
            float scale) {
        this(original, createTransformation(x, y, z, rotX, rotY, rotZ, scale, scale, scale));
    }

    public TRSRBakedModel(
            BakedModel original,
            float x, float y, float z,
            float rotX, float rotY, float rotZ,
            float scaleX, float scaleY, float scaleZ) {
        this(original, createTransformation(x, y, z, rotX, rotY, rotZ, scaleX, scaleY, scaleZ));
    }

    public TRSRBakedModel(BakedModel original, Transformation transformation) {
        this.original = original;

        IQuadTransformer transformer = QuadTransformers.applying(transformation);

        this.general = new ArrayList<>(
                transformer.process(original.getQuads(null, null, RandomSource.create(0)))
        );

        this.faces = new ArrayList<>(Direction.values().length);

        for (Direction direction : Direction.values()) {
            faces.add(new ArrayList<>(
                    transformer.process(original.getQuads(null, direction, RandomSource.create(0)))
            ));
        }
    }

    private static Transformation createTransformation(
            float x, float y, float z,
            float rotX, float rotY, float rotZ,
            float scaleX, float scaleY, float scaleZ) {

        org.joml.Quaternionf rotation = new org.joml.Quaternionf()
                .rotationYXZ(rotY, rotX, rotZ);

        org.joml.Matrix4f matrix = new org.joml.Matrix4f()
                .translate(0.5F, 0.5F, 0.5F)
                .translate(x, y, z)
                .rotate(rotation)
                .scale(scaleX, scaleY, scaleZ)
                .translate(-0.5F, -0.5F, -0.5F);

        return new Transformation(matrix);
    }

    @Override
    public List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            RandomSource random) {

        if (side != null) {
            return faces.get(side.ordinal());
        }

        return general;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean isGui3d() {
        return original.isGui3d();
    }

    @Override
    public boolean usesBlockLight() {
        return original.usesBlockLight();
    }

    @Override
    public boolean isCustomRenderer() {
        return original.isCustomRenderer();
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return original.getParticleIcon();
    }

    @Override
    public ItemTransforms getTransforms() {
        return original.getTransforms();
    }

    @Override
    public ItemOverrides getOverrides() {
        return original.getOverrides();
    }

    @Override
    public BakedModel applyTransform(
            net.minecraft.world.item.ItemDisplayContext transformType,
            PoseStack poseStack,
            boolean applyLeftHandTransform) {
        return original.applyTransform(transformType, poseStack, applyLeftHandTransform);
    }
}
