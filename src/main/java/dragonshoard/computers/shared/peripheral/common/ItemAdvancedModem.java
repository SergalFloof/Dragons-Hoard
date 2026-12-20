package dragonshoard.computers.shared.peripheral.common;

import dragonshoard.computers.shared.peripheral.PeripheralType;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nonnull;

public class ItemAdvancedModem extends ItemPeripheralBase
{
    public ItemAdvancedModem(Block block, Item.Properties properties)
    {
        super(block, properties);
    }

    @Nonnull
    public ItemStack create(PeripheralType type, String label, int quantity)
    {
        if (type != PeripheralType.AdvancedModem)
        {
            return ItemStack.EMPTY;
        }

        ItemStack stack = new ItemStack(this, quantity);

        if (label != null)
        {
            stack.setHoverName(Component.literal(label));
        }

        return stack;
    }

    @Override
    public PeripheralType getPeripheralType(int damage)
    {
        return PeripheralType.AdvancedModem;
    }
}