package dragonshoard.computers.shared.peripheral.common;

import dragonshoard.computers.shared.peripheral.PeripheralType;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public abstract class ItemPeripheralBase extends BlockItem implements IPeripheralItem
{
    protected ItemPeripheralBase(Block block, Item.Properties properties)
    {
        super(block, properties.stacksTo(64));
    }

    public abstract PeripheralType getPeripheralType(int damage);

    @Override
    public final PeripheralType getPeripheralType(@Nonnull ItemStack stack)
    {
        return getPeripheralType(stack.getDamageValue());
    }

    @Nullable
    @Override
    protected BlockState getPlacementState(BlockPlaceContext context)
    {
        return super.getPlacementState(context);
    }
}