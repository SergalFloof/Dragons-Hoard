package dragonshoard.arboretum.core.models.baker;

import dragonshoard.arboretum.api.core.IModelBaker;
import dragonshoard.arboretum.core.models.ModelBlockCached;
import dragonshoard.core.client.model.IMultipassBlock;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.data.ModelData;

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
        return blockClass.cast(state.getBlock())
                .getWorldKey(state, extraData);
    }

    @Override
    protected void bakeBlock(
            B block,
            ModelData extraData,
            K key,
            IModelBaker baker,
            boolean inventory
    ) {
        if (key == null) {
            return;
        }

        for (int pass = 0; pass < block.getRenderPasses(); pass++) {
            TextureAtlasSprite[] sprites = new TextureAtlasSprite[6];

            for (Direction facing : Direction.values()) {
                TextureAtlasSprite sprite =
                        block.getSprite(key, facing, pass);
                sprites[facing.ordinal()] = sprite;

            }

            baker.addBlockModel(null, sprites, pass);

        }

        // Set the particle sprite.
        // Pass -1 retrieves the particle sprite.
        TextureAtlasSprite particleSprite = block.getSprite(key, null, -1);
        baker.setParticleSprite(particleSprite);

    }
}