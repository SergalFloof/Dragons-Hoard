
package dragonshoard.forestry.core.models;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

import dragonshoard.forestry.core.utils.ResourceUtil;

public abstract class ModelBlockCustom<B extends Block, K> implements BakedModel {

    @Nullable
    private ItemOverrides overrideList;

    protected final Class<B> blockClass;

    @Nullable
    protected BakedModel blockModel;

    @Nullable
    protected BakedModel itemModel;

    protected ModelBlockCustom(Class<B> blockClass) {
        this.blockClass = blockClass;
    }

    protected BakedModel bakeModel(BlockState state, K key, B block) {
        return this.blockModel = bakeBlock(block, key, false);
    }

    protected BakedModel getModel(BlockState state) {
        Preconditions.checkArgument(
                this.blockClass.isInstance(state.getBlock())
        );

        K worldKey = getWorldKey(state);
        B block = this.blockClass.cast(state.getBlock());

        return bakeModel(state, worldKey, block);
    }

    protected BakedModel bakeModel(ItemStack stack, K key) {
        Block block = Block.byItem(stack.getItem());

        Preconditions.checkArgument(this.blockClass.isInstance(block));

        B forestryBlock = this.blockClass.cast(block);

        return this.itemModel = bakeBlock(forestryBlock, key, true);
    }

    protected BakedModel getModel(ItemStack stack, Level level) {
        return bakeModel(stack, getInventoryKey(stack));
    }

    @Override
    public List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            RandomSource rand,
            ModelData extraData,
            @Nullable RenderType renderType
    ) {
        Preconditions.checkNotNull(state);

        BakedModel model = getModel(state);

        return model.getQuads(
                state,
                side,
                rand,
                extraData,
                renderType
        );
    }

    @Override
    public List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            RandomSource rand
    ) {
        return getQuads(
                state,
                side,
                rand,
                ModelData.EMPTY,
                null
        );
    }

    @Override
    public boolean useAmbientOcclusion() {
        return (this.itemModel != null || this.blockModel != null)
                && (this.blockModel != null
                ? this.blockModel.useAmbientOcclusion()
                : this.itemModel.useAmbientOcclusion());
    }

    @Override
    public boolean isGui3d() {
        return this.itemModel != null && this.itemModel.isGui3d();
    }

    @Override
    public boolean isCustomRenderer() {
        return (this.itemModel != null || this.blockModel != null)
                && (this.blockModel != null
                ? this.blockModel.isCustomRenderer()
                : this.itemModel.isCustomRenderer());
    }

    @Override
    public boolean usesBlockLight() {
        return this.itemModel != null && this.itemModel.usesBlockLight();
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        if (this.blockModel != null) {
            return this.blockModel.getParticleIcon();
        }

        return Minecraft.getInstance()
                .getTextureAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS)
                .apply(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation());
    }

    @Override
    public ItemTransforms getTransforms() {
        if (this.itemModel == null) {
            return ItemTransforms.NO_TRANSFORMS;
        }

        return this.itemModel.getTransforms();
    }

    protected ItemOverrides createOverrides() {
        return new DefaultItemOverrideList();
    }

    @Override
    public ItemOverrides getOverrides() {
        if (this.overrideList == null) {
            this.overrideList = createOverrides();
        }

        return this.overrideList;
    }

    protected abstract K getInventoryKey(ItemStack stack);

    protected abstract K getWorldKey(BlockState state);

    protected abstract BakedModel bakeBlock(
            B block,
            K key,
            boolean inventory
    );

    private class DefaultItemOverrideList extends ItemOverrides {

        @Override
        public BakedModel resolve(
                BakedModel originalModel,
                ItemStack stack,
                @Nullable ClientLevel level,
                @Nullable LivingEntity entity,
                int seed
        ) {
            if (level == null) {
                level = Minecraft.getInstance().level;
            }

            return getModel(stack, level);
        }
    }
}
