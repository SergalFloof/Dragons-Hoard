
package dragonshoard.arboretum.farming.logic.farmables;

import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.api.farming.IFarmableInfo;
import dragonshoard.arboretum.farming.logic.crops.CropDestroy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class FarmableSapling implements IFarmable {

    protected final ItemStack germling;
    protected final boolean ignoreMetadata;
    protected final Block saplingBlock;
    protected final ItemStack[] windfall;

    public FarmableSapling(ItemStack germling, ItemStack[] windfall) {
        this(germling, windfall, true);
    }

    public FarmableSapling(
            ItemStack germling,
            ItemStack[] windfall,
            boolean addSubItems) {
        this.germling = germling;
        this.windfall = windfall;
        this.saplingBlock = Block.byItem(germling.getItem());
        this.ignoreMetadata = addSubItems;
    }

    @Override
    public boolean plantSaplingAt(
            Player player,
            ItemStack germling,
            Level level,
            BlockPos pos) {

        if (saplingBlock == null) {
            return false;
        }

        ItemStack copy = germling.copy();
        BlockPos clickedPos = pos.below();

        BlockHitResult hitResult = new BlockHitResult(
                Vec3.atCenterOf(clickedPos),
                Direction.UP,
                clickedPos,
                false
        );

        InteractionResult result = copy.useOn(
                new net.minecraft.world.item.context.UseOnContext(
                        player,
                        InteractionHand.MAIN_HAND,
                        hitResult
                )
        );

        return result.consumesAction();
    }

    @Override
    public boolean isSaplingAt(
            Level level,
            BlockPos pos,
            BlockState blockState) {
        return blockState.is(saplingBlock);
    }

    @Override
    public ICrop getCropAt(
            Level level,
            BlockPos pos,
            BlockState blockState) {

        if (!blockState.is(BlockTags.LOGS)) {
            return null;
        }

        return new CropDestroy(level, blockState, pos);
    }


@Override
public boolean isGermling(ItemStack itemstack) {
    if (ignoreMetadata) {
        return itemstack.is(germling.getItem());
    }

    return ItemStack.isSameItemSameTags(germling, itemstack);
}

@Override
public void addInformation(IFarmableInfo info) {
    NonNullList<ItemStack> germlings = NonNullList.create();

    // Modern Forge no longer provides the old Item creative-tab
    // enumeration methods. Keep the configured stack as the fallback.
    germlings.add(germling.copy());

    info.addGermlings(germlings);
    info.addProducts(windfall);
}

@Override
public boolean isWindfall(ItemStack itemstack) {
    for (ItemStack drop : windfall) {
        if (ItemStack.isSameItemSameTags(drop, itemstack)) {
            return true;
        }
    }

    return false;
}

}
