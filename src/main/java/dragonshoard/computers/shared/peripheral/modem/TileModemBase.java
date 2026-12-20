package dragonshoard.computers.shared.peripheral.modem;

import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.shared.common.BlockGeneric;
import dragonshoard.computers.shared.peripheral.common.TilePeripheralBase;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public abstract class TileModemBase extends TilePeripheralBase
{
    private static final AABB[] BOXES =
    {
        new AABB(0.125, 0.0, 0.125, 0.875, 0.1875, 0.875), // Down
        new AABB(0.125, 0.8125, 0.125, 0.875, 1.0, 0.875), // Up
        new AABB(0.125, 0.125, 0.0, 0.875, 0.875, 0.1875), // North
        new AABB(0.125, 0.125, 0.8125, 0.875, 0.875, 1.0), // South
        new AABB(0.0, 0.125, 0.125, 0.1875, 0.875, 0.875), // West
        new AABB(0.8125, 0.125, 0.125, 1.0, 0.875, 0.875)  // East
    };

    protected ModemPeripheral m_modem;

    protected TileModemBase(
        BlockEntityType<?> type,
        BlockPos pos,
        net.minecraft.world.level.block.state.BlockState state
    )
    {
        super(type, pos, state);
        m_modem = createPeripheral();
    }

    protected abstract ModemPeripheral createPeripheral();

    @Override
    public synchronized void destroy()
    {
        if (m_modem != null)
        {
            m_modem.destroy();
            m_modem = null;
        }
    }

    @Override
    public boolean isSolidOnSide(int side)
    {
        return false;
    }

    @Override
    public void onNeighbourChange()
    {
        if (level == null)
        {
            return;
        }

        Direction direction = getDirection();
        BlockPos supportPos = getBlockPos().relative(direction);

        if (!level.getBlockState(supportPos).isFaceSturdy(
            level,
            supportPos,
            direction.getOpposite()
        ))
        {
        	BlockGeneric block = getBlock();

        	if (block != null)
        	{
        	    block.dropAllItems(level, getBlockPos(), false);
        	}

            level.removeBlock(getBlockPos(), false);
        }
    }

    @Nonnull
    @Override
    public AABB getBounds()
    {
        int direction = getDirection().ordinal();

        if (direction >= 0 && direction < BOXES.length)
        {
            return BOXES[direction];
        }

        return new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
    }

    @Override
    public void tick()
    {
        super.tick();

        if (level != null && !level.isClientSide && m_modem != null)
        {
            if (m_modem.pollChanged())
            {
                updateAnim();
            }
        }
    }

    protected void updateAnim()
    {
        if (m_modem != null && m_modem.isActive())
        {
            setAnim(1);
        }
        else
        {
            setAnim(0);
        }
    }

    @Override
    protected final void readDescription(@Nonnull CompoundTag tag)
    {
        super.readDescription(tag);
        updateBlock();
    }

    // IPeripheralTile implementation

    @Nullable
    @Override
    public IPeripheral getPeripheral(@Nullable Direction side)
    {
        if (side == getDirection())
        {
            return m_modem;
        }

        return null;
    }

    protected boolean isAttached()
    {
        return m_modem != null && m_modem.getComputer() != null;
    }
}
