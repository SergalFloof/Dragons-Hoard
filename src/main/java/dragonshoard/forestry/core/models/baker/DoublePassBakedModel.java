package dragonshoard.forestry.core.models.baker;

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

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public class DoublePassBakedModel implements BakedModel {

    private static final int COLOR_OFFSET =
        net.minecraft.client.renderer.texture.TextureAtlasSprite.class == null
            ? 0 : 0;

    private final BakedModel mainModel;

    private final int primaryColor;
    private final int secondaryColor;

    /**
     * Colorizes quads according to their tint index:
     * tint index 0 uses primaryColor, and tint index 1 uses secondaryColor.
     */
    public DoublePassBakedModel(
        BakedModel mainModel,
        int primaryColor,
        int secondaryColor
    ) {
        this.mainModel = mainModel;
        this.primaryColor = convertColor(primaryColor);
        this.secondaryColor = convertColor(secondaryColor);
    }

    private static int convertColor(int color) {
        return 0xFF000000 | (Integer.reverseBytes(color) >>> 8);
    }

    @Override
    public List<BakedQuad> getQuads(
        @Nullable BlockState state,
        @Nullable Direction side,
        RandomSource random
    ) {
        List<BakedQuad> quads = mainModel.getQuads(state, side, random);
        List<BakedQuad> recolored = new ArrayList<>(quads.size());

        for (BakedQuad quad : quads) {
            if (quad.isTinted()) {
                int color = quad.getTintIndex() == 0
                    ? primaryColor
                    : secondaryColor;

                recolored.add(recolorQuad(quad, color));
            } else {
                recolored.add(quad);
            }
        }

        return recolored;
    }

    private BakedQuad recolorQuad(BakedQuad quad, int color) {
        int[] vertexData = quad.getVertices().clone();

        // Default Minecraft block vertex format stores four integers per vertex.
        // The packed color is at integer offset 3.
        final int vertexStride = 8;
        final int colorOffset = 3;

        for (int vertex = 0; vertex < 4; vertex++) {
            vertexData[vertex * vertexStride + colorOffset] = color;
        }

        return new BakedQuad(
            vertexData,
            quad.getTintIndex(),
            quad.getDirection(),
            quad.getSprite(),
            quad.isShade()
        );
    }

    @Override
    public boolean useAmbientOcclusion() {
        return mainModel.useAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return mainModel.isGui3d();
    }

    @Override
    public boolean usesBlockLight() {
        return mainModel.usesBlockLight();
    }

    @Override
    public boolean isCustomRenderer() {
        return mainModel.isCustomRenderer();
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return mainModel.getParticleIcon();
    }

    @Override
    public ItemTransforms getTransforms() {
        return mainModel.getTransforms();
    }

    @Override
    public ItemOverrides getOverrides() {
        return mainModel.getOverrides();
    }
}