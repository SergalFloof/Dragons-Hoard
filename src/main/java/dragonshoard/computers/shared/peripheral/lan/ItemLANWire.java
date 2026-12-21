package dragonshoard.computers.shared.peripheral.lan;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ItemLANWire extends BlockItem
{
    public ItemLANWire(Block block, Item.Properties properties)
    {
        super(block, properties);
    }
    
    private static final String[] CHANNEL_NAMES = {
    	    "blue",
    	    "red",
    	    "green",
    	    "yellow",
    	    "orange",
    	    "purple",
    	    "cyan",
    	    "white",
    	    "black",
    	    "gray",
    	    "lime",
    	    "pink",
    	    "brown",
    	    "light_blue",
    	    "magenta",
    	    "light_gray"
    	};

    	@Override
    	public Component getName(ItemStack stack)
    	{
    	    int type = Math.max(0, Math.min(15, stack.getDamageValue()));

    	    return Component.translatable(
    	        "item.dragons_computers.lan_wire." + CHANNEL_NAMES[type]
    	    );
    	}

    @Override
    protected BlockState getPlacementState(BlockPlaceContext context)
    {
        BlockState state = super.getPlacementState(context);

        if (state == null)
        {
            return null;
        }

        int type = context.getItemInHand().getDamageValue();
        type = Math.max(0, Math.min(15, type));

        state = state.setValue(BlockLANWire.Properties.TYPE, type);

        return ((BlockLANWire) getBlock()).getConnectionState(
            state,
            context.getLevel(),
            context.getClickedPos()
        );
    }

    public ItemStack create(int type, int quantity)
    {
        type = Math.max(0, Math.min(15, type));

        ItemStack stack = new ItemStack(this, quantity);
        stack.setDamageValue(type);
        
        stack.getOrCreateTag().putInt("CustomModelData", type);

        return stack;
    }
}