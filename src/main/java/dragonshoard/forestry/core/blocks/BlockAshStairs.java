
package dragonshoard.forestry.core.blocks;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;

public class BlockAshStairs extends StairBlock implements IItemModelRegister {

    public BlockAshStairs(BlockState modelState) {
        super(() -> modelState, BlockBehaviour.Properties.of()
                .strength(2.0F, 10.0F)
                .sound(net.minecraft.world.level.block.SoundType.STONE));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0);
    }
}
