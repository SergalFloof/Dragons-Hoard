package dragonshoard.binnie.core.models;

import dragonshoard.binnie.core.block.IMultipassBlock;
import dragonshoard.forestry.core.models.ModelBlockCached;
import dragonshoard.forestry.core.models.baker.ModelBaker;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.data.ModelData;

import javax.annotation.Nullable;

@OnlyIn(Dist.CLIENT)
public class ModelMutlipass<B extends Block & IMultipassBlock<K>, K>
        extends ModelBlockCached<B, K> {

    public ModelMutlipass(Class<B> blockClass) {
        super(blockClass);
    }

    @Override
    protected K getInventoryKey(ItemStack stack) {
        Block block = Block.byItem(stack.getItem());

        if (!blockClass.isInstance(block)) {
            return null;
        }

        return blockClass.cast(block).getInventoryKey(stack);
    }

    @Override
    protected K getWorldKey(BlockState state, ModelData extraData) {
        return blockClass.cast(state.getBlock()).getWorldKey(state);
    }

    @Override
    protected void bakeBlock(
            B block,
            ModelData extraData,
            K key,
            ModelBaker baker,
            boolean inventory
    ) {
        if (key == null) {
            return;
        }

        for (int pass = 0; pass < block.getRenderPasses(); pass++) {
            TextureAtlasSprite[] sprites = new TextureAtlasSprite[6];

            for (Direction facing : Direction.values()) {
                sprites[facing.ordinal()] =
                        block.getSprite(key, facing, pass);
            }

            baker.addBlockModel(null, sprites, pass);
        }

        // Set the particle sprite.
        // Pass -1 retrieves the particle sprite.
        baker.setParticleSprite(block.getSprite(key, null, -1));
    }
}