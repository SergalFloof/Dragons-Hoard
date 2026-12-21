package dragonshoard.computers.shared.computer.items;

import dragonshoard.computers.shared.computer.blocks.IComputerTile;
import dragonshoard.computers.shared.computer.core.ComputerFamily;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import javax.annotation.Nonnull;

public class ItemComputer extends ItemComputerBase
{
    public static final int HIGHEST_DAMAGE_VALUE_ID = 16382;

    private static final String COMPUTER_ID_TAG = "computerID";

    public ItemComputer(Block block)
    {
        super(block);
    }

    public ItemStack create(int id, String label, ComputerFamily family)
    {
        if (family != ComputerFamily.Normal
            && family != ComputerFamily.Advanced)
        {
            return ItemStack.EMPTY;
        }

        ItemStack result = new ItemStack(this, 1);

        // Store the computer family independently of item damage.
        result.getOrCreateTag().putInt(
            "ComputerFamily",
            family == ComputerFamily.Advanced ? 1 : 0
        );

        // Keep CustomModelData for the Advanced Computer model.
        if (family == ComputerFamily.Advanced)
        {
            result.getOrCreateTag().putInt("CustomModelData", 1);
        }

        // Store computer IDs using NBT.
        if (id >= 0)
        {
            result.getOrCreateTag().putInt(COMPUTER_ID_TAG, id);
        }

        if (label != null)
        {
            result.setHoverName(Component.literal(label));
        }

        return result;
    }

    @Override
    public InteractionResult place(BlockPlaceContext context)
    {
        InteractionResult result = super.place(context);

        if (result.consumesAction())
        {
            Level level = context.getLevel();

            if (!level.isClientSide)
            {
                BlockPos pos = context.getClickedPos();

                if (level.getBlockEntity(pos) instanceof IComputerTile computer)
                {
                    setupComputerAfterPlacement(
                        context.getItemInHand(),
                        computer
                    );
                }
            }
        }

        return result;
    }

    private void setupComputerAfterPlacement(
        ItemStack stack,
        IComputerTile computer
    )
    {
        int id = getComputerID(stack);

        if (id >= 0)
        {
            computer.setComputerID(id);
        }

        String label = getLabel(stack);

        if (label != null)
        {
            computer.setLabel(label);
        }
    }

    @Override
    public int getComputerID(@Nonnull ItemStack stack)
    {
        CompoundTag tag = stack.getTag();

        if (tag != null && tag.contains(COMPUTER_ID_TAG))
        {
            return tag.getInt(COMPUTER_ID_TAG);
        }

        int damage = stack.getDamageValue() & 0x3fff;
        return damage - 1;
    }

    @Override
    public ComputerFamily getFamily(int damage)
    {
        if ((damage & 0x4000) != 0)
        {
            return ComputerFamily.Advanced;
        }

        return ComputerFamily.Normal;
    }
    
    @Override
    public ComputerFamily getFamily(@Nonnull ItemStack stack)
    {
        CompoundTag tag = stack.getTag();

        if (tag != null && tag.contains("ComputerFamily"))
        {
            return tag.getInt("ComputerFamily") == 1
                ? ComputerFamily.Advanced
                : ComputerFamily.Normal;
        }

        return getFamily(stack.getDamageValue());
    }
    
    @Override
    public Component getName(ItemStack stack)
    {
        if (getFamily(stack) == ComputerFamily.Advanced)
        {
            return Component.translatable(
                "block.dragons_computers.advanced_computer"
            );
        }

        return Component.translatable(
            "block.dragons_computers.computer"
        );
    }
}