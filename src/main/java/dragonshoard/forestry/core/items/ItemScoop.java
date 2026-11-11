package dragonshoard.forestry.core.items;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.api.core.IToolScoop;
import dragonshoard.forestry.apiculture.blocks.BlockBeeHives;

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
