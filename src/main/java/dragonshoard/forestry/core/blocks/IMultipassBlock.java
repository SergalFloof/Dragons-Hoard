package dragonshoard.forestry.core.blocks;

import net.minecraftforge.client.model.data.ModelData;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public interface IMultipassBlock<K> {

	default AABB getItemBoundingBox() {
	    return new AABB(0, 0, 0, 1, 1, 1);
	}

    @OnlyIn(Dist.CLIENT)
    int getRenderPasses();

    @OnlyIn(Dist.CLIENT)
    K getInventoryKey(ItemStack stack);

    @OnlyIn(Dist.CLIENT)
    K getWorldKey(BlockState state, ModelData extraData);

    /**
     * Pass -1 and facing null to retrieve the particle sprite.
     */
    @OnlyIn(Dist.CLIENT)
    TextureAtlasSprite getSprite(@Nullable K key, @Nullable Direction facing, int pass);
}