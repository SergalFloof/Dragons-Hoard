package dragonshoard.arboretum.apiculture.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.List;

public class BlockEctoplasm extends WebBlock {

    public BlockEctoplasm() {
        super(BlockBehaviour.Properties.of()
                .strength(0.5F));
    }

    @Override
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 1;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return builder.getLevel().getRandom().nextInt(5) == 0
                ? List.of(new ItemStack(Items.SLIME_BALL))
                : List.of();
    }
}
