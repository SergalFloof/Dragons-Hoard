
package dragonshoard.core.client.model;

import java.util.List;

import org.joml.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.client.model.data.ModelData;

/**
 * Provides a simple way of rendering an item model with just a list of quads.
 * This provides transforms that make it simple to render as a block, item,
 * or tool.
 */
public class ModelItemSimple implements BakedModel {
    public static final ItemTransforms TRANSFORM_DEFAULT = ItemTransforms.NO_TRANSFORMS;
    public static final ItemTransforms TRANSFORM_BLOCK;
    public static final ItemTransforms TRANSFORM_PLUG_AS_ITEM;
    public static final ItemTransforms TRANSFORM_PLUG_AS_ITEM_BIGGER;
    public static final ItemTransforms TRANSFORM_PLUG_AS_BLOCK;
    public static final ItemTransforms TRANSFORM_ITEM;

    static {
        ItemTransform thirdpLeft = def(75, 45, 0, 0, 2.5, 0, 0.375);
        ItemTransform thirdpRight = def(75, 225, 0, 0, 2.5, 0, 0.375);
        ItemTransform firstpLeft = def(0, 225, 0, 0, 0, 0, 0.4);
        ItemTransform firstpRight = def(0, 45, 0, 0, 0, 0, 0.4);
        ItemTransform head = def(0, 0, 0, 0, 0, 0, 1);
        ItemTransform gui = def(30, 225, 0, 0, 0, 0, 0.625);
        ItemTransform ground = def(0, 0, 0, 0, 3, 0, 0.25);
        ItemTransform fixed = def(0, 0, 0, 0, 0, 0, 0.5);

        TRANSFORM_BLOCK = new ItemTransforms(
            thirdpLeft, thirdpRight, firstpLeft, firstpRight,
            head, gui, ground, fixed
        );

        ItemTransform itemHead = def(0, 0, 0, 0, 0, 0, 1);
        ItemTransform itemGui = def(0, 90, 0, 0, 0, 0, 1);
        ItemTransform itemGround = def(0, 0, 0, 0, 3, 0, 0.5);
        ItemTransform itemFixed = def(0, 0, 0, 0, 0, 0, 0.85);

        firstpLeft = def(0, 225, 0, 0, 0, -4, 0.4);
        firstpRight = def(0, 45, 0, 0, 0, -4, 0.4);

        TRANSFORM_PLUG_AS_ITEM = new ItemTransforms(
            thirdpLeft, thirdpRight, firstpLeft, firstpRight,
            itemHead, itemGui, itemGround, itemFixed
        );

        TRANSFORM_PLUG_AS_ITEM_BIGGER = scale(TRANSFORM_PLUG_AS_ITEM, 1.8f);

        thirdpLeft = def(75, 45, 0, 0, 2.5, 0, 0.375);
        thirdpRight = def(75, 225, 0, 0, 2.5, 0, 0.375);
        firstpLeft = def(0, 45, 0, 0, 0, 0, 0.4);
        firstpRight = def(0, 225, 0, 0, 0, 0, 0.4);
        gui = def(30, 135, 0, -3, 1.5, 0, 0.625);

        TRANSFORM_PLUG_AS_BLOCK = new ItemTransforms(
            thirdpLeft, thirdpRight, firstpLeft, firstpRight,
            head, gui, ground, fixed
        );

        ground = def(0, 0, 0, 0, 2, 0, 0.5);
        head = def(0, 180, 0, 0, 13, 7, 1);
        thirdpRight = def(0, 0, 0, 0, 3, 1, 0.55);
        firstpRight = def(0, -90, 25, 1.13, 3.2, 1.13, 0.68);
        thirdpLeft = thirdpRight;
        firstpLeft = firstpRight;
        fixed = def(0, 180, 0, 0, 0, 0, 1);
        gui = def(0, 0, 0, 0, 0, 0, 1);

        TRANSFORM_ITEM = new ItemTransforms(
            thirdpLeft, thirdpRight, firstpLeft, firstpRight,
            head, gui, ground, fixed
        );
    }

    private static ItemTransforms scale(ItemTransforms from, float by) {
        return new ItemTransforms(
            scale(from.thirdPersonLeftHand, by),
            scale(from.thirdPersonRightHand, by),
            scale(from.firstPersonLeftHand, by),
            scale(from.firstPersonRightHand, by),
            scale(from.head, by),
            scale(from.gui, by),
            scale(from.ground, by),
            scale(from.fixed, by)
        );
    }

    private static ItemTransform scale(ItemTransform from, float by) {
        return new ItemTransform(
            new Vector3f(from.rotation),
            new Vector3f(from.translation),
            new Vector3f(from.scale).mul(by)
        );
    }

    private static ItemTransform def(
        double rx, double ry, double rz,
        double tx, double ty, double tz,
        double scale
    ) {
        return def(
            (float) rx, (float) ry, (float) rz,
            (float) tx, (float) ty, (float) tz,
            (float) scale
        );
    }

    private static ItemTransform def(
        float rx, float ry, float rz,
        float tx, float ty, float tz,
        float scale
    ) {
        Vector3f rotation = new Vector3f(rx, ry, rz);
        Vector3f translation = new Vector3f(tx / 16f, ty / 16f, tz / 16f);

        return new ItemTransform(
            rotation,
            translation,
            new Vector3f(scale, scale, scale)
        );
    }

    private final boolean isGui3d;
    private final List<BakedQuad> quads;
    private final TextureAtlasSprite particle;
    private final ItemTransforms transforms;

    public ModelItemSimple(
        List<BakedQuad> quads,
        ItemTransforms transforms,
        boolean isGui3d
    ) {
        this.quads = quads == null ? List.of() : List.copyOf(quads);
        this.isGui3d = isGui3d;
        this.transforms = transforms == null
            ? ItemTransforms.NO_TRANSFORMS
            : transforms;

        if (this.quads.isEmpty()) {
        	particle = Minecraft.getInstance()
        		    .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
        		    .apply(MissingTextureAtlasSprite.getLocation());
        } else {
            particle = this.quads.get(0).getSprite();
        }
    }

    @Override
    public List<BakedQuad> getQuads(
        BlockState state,
        Direction side,
        RandomSource rand,
        ModelData extraData,
        net.minecraft.client.renderer.RenderType renderType
    ) {
        return side == null ? quads : List.of();
    }
    
    @Override
    public List<BakedQuad> getQuads(
        BlockState state,
        Direction side,
        RandomSource rand
    ) {
        return side == null ? quads : List.of();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean isGui3d() {
        return isGui3d;
    }

    @Override
    public boolean usesBlockLight() {
        return true;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return particle;
    }

    @Override
    public ItemTransforms getTransforms() {
        return transforms;
    }

    @Override
    public ItemOverrides getOverrides() {
        return ItemOverrides.EMPTY;
    }
}
