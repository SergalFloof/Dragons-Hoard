package dragonshoard.arboretum.botany.farming;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;

import dragonshoard.arboretum.api.farming.ICrop;

public class FlowerCrop implements ICrop {

    private final NonNullList<ItemStack> drops = NonNullList.create();
    private final BlockPos position;

    public FlowerCrop(BlockPos pos, ItemStack... drops) {
        Collections.addAll(this.drops, drops);
        this.position = pos;
    }

    @Override
    public NonNullList<ItemStack> harvest() {
        return drops;
    }

    @Override
    public BlockPos getPosition() {
        return position;
    }
}