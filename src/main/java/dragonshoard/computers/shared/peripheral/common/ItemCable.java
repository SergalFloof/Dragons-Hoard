package dragonshoard.computers.shared.peripheral.common;

import dragonshoard.computers.shared.peripheral.PeripheralType;
import dragonshoard.computers.shared.peripheral.modem.TileCable;
import dragonshoard.computers.shared.registry.BlockRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.annotation.Nonnull;

public class ItemCable extends ItemPeripheralBase
{
    public ItemCable(Block block, Item.Properties properties)
    {
        super(block, properties);
    }

    @Nonnull
    public ItemStack create(PeripheralType type, String label, int quantity)
    {
        int damage;

        switch (type)
        {
            case Cable:
                damage = 0;
                break;

            case WiredModem:
                damage = 1;
                break;

            default:
                return ItemStack.EMPTY;
        }

        ItemStack stack = new ItemStack(this, quantity);
        stack.setDamageValue(damage);

        if (type == PeripheralType.WiredModem)
        {
            stack.getOrCreateTag().putInt("CustomModelData", 1);
        }

        if (label != null)
        {
            stack.setHoverName(
                Component.literal(label)
            );
        }
        else if (type == PeripheralType.WiredModem)
        {
            stack.setHoverName(
                Component.translatable(
                    "block.dragons_computers.wired_modem"
                )
            );
        }

        return stack;
    }

    @Override
    public InteractionResult useOn(UseOnContext context)
    {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (player == null)
        {
            return InteractionResult.PASS;
        }

        BlockPos pos = context.getClickedPos();
        Direction side = context.getClickedFace();

        if (stack.isEmpty())
        {
            return InteractionResult.FAIL;
        }

        PeripheralType type = getPeripheralType(stack);

        BlockState existingState = level.getBlockState(pos);
        Block existingBlock = existingState.getBlock();

        // Try to add a cable to an existing modem.
        if (existingBlock == BlockRegistration.CABLE.get())
        {
            PeripheralType existingType =
                ((BlockCable) BlockRegistration.CABLE.get()).getPeripheralType(existingState);

            if (existingType == PeripheralType.WiredModem &&
                type == PeripheralType.Cable)
            {
                return addCable(level, pos, existingState, stack, player);
            }
        }

        // Try to add a cable or modem to the side of another block.
        if (!existingState.isAir() &&
            (type == PeripheralType.Cable ||
             existingState.isFaceSturdy(level, pos, side)))
        {
            BlockPos offset = pos.relative(side);
            BlockState offsetState = level.getBlockState(offset);

            if (offsetState.getBlock() == BlockRegistration.CABLE.get())
            {
                PeripheralType offsetType =
                    ((BlockCable) BlockRegistration.CABLE.get()).getPeripheralType(offsetState);

                // Try to add a modem to an existing cable.
                if (offsetType == PeripheralType.Cable &&
                    type == PeripheralType.WiredModem)
                {
                    BlockState newState = offsetState.setValue(
                        BlockCable.Properties.MODEM,
                        BlockCableModemVariant.fromFacing(side.getOpposite())
                    );

                    return updateCable(level, offset, newState, stack, player);
                }

                // Try to add a cable to an existing modem.
                if (offsetType == PeripheralType.WiredModem &&
                    type == PeripheralType.Cable)
                {
                    BlockState newState = offsetState.setValue(
                        BlockCable.Properties.CABLE,
                        true
                    );

                    return updateCable(level, offset, newState, stack, player);
                }
            }
        }

        // No special cable interaction. Use normal block placement.
        return super.useOn(context);
    }

    private InteractionResult addCable(
        Level level,
        BlockPos pos,
        BlockState existingState,
        ItemStack stack,
        Player player)
    {
        BlockState newState = existingState.setValue(
            BlockCable.Properties.CABLE,
            true
        );

        return updateCable(level, pos, newState, stack, player);
    }

    private InteractionResult updateCable(
        Level level,
        BlockPos pos,
        BlockState newState,
        ItemStack stack,
        Player player)
    {
        if (level.isClientSide)
        {
            return InteractionResult.SUCCESS;
        }

        if (!level.setBlock(pos, newState, 3))
        {
            return InteractionResult.FAIL;
        }

        SoundType soundType = newState.getSoundType(level, pos, player);

        level.playSound(
            null,
            pos,
            soundType.getPlaceSound(),
            SoundSource.BLOCKS,
            (soundType.getVolume() + 1.0F) / 2.0F,
            soundType.getPitch() * 0.8F
        );

        stack.shrink(1);

        BlockEntity tile = level.getBlockEntity(pos);

        if (tile instanceof TileCable cable)
        {
            cable.networkChanged();
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public PeripheralType getPeripheralType(int damage)
    {
        switch (damage)
        {
            case 1:
                return PeripheralType.WiredModem;

            case 0:
            default:
                return PeripheralType.Cable;
        }
    }
}