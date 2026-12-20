package dragonshoard.arboretum.core.items;

import dragonshoard.arboretum.api.core.IToolScoop;
import dragonshoard.arboretum.apiculture.blocks.BlockBeeHives;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class ItemScoop extends ItemForestryTool implements IToolScoop {

    public ItemScoop() {
        super(ItemStack.EMPTY, new Item.Properties()
                .stacksTo(1)
                .durability(10));

        setEfficiencyOnProperMaterial(2.0F);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (state.getBlock() instanceof BlockBeeHives) {
            return 2.0F;
        }

        return super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(BlockState state) {
        return state.getBlock() instanceof BlockBeeHives
                || super.isCorrectToolForDrops(state);
    }
}
