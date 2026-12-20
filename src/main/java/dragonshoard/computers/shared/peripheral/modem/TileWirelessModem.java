package dragonshoard.computers.shared.peripheral.modem;

import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.shared.peripheral.common.BlockPeripheral;
import dragonshoard.computers.shared.peripheral.common.BlockPeripheralVariant;
import dragonshoard.computers.shared.registry.BlockEntityRegistration;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class TileWirelessModem extends TileModemBase
{
    private static class Peripheral extends WirelessModemPeripheral
    {
        private final TileModemBase m_entity;

        public Peripheral(TileModemBase entity)
        {
            super(false);
            m_entity = entity;
        }

        @Nonnull
        @Override
        public Level getWorld()
        {
            return m_entity.getLevel();
        }

        @Nonnull
        @Override
        public Vec3 getPosition()
        {
            BlockPos pos = m_entity.getBlockPos()
                .relative(m_entity.getDirection());

            return new Vec3(
                pos.getX(),
                pos.getY(),
                pos.getZ()
            );
        }

        @Override
        public boolean equals(@Nullable IPeripheral other)
        {
            return other instanceof Peripheral
                && ((Peripheral) other).m_entity == m_entity;
        }
    }

    public TileWirelessModem(
        BlockPos pos,
        BlockState state
    )
    {
        super(
            BlockEntityRegistration.WIRELESS_MODEM.get(),
            pos,
            state
        );
    }

    @Override
    public Direction getDirection()
    {
        BlockPeripheralVariant variant =
            getBlockState().getValue(
                BlockPeripheral.Properties.VARIANT
            );

        switch (variant)
        {
            case WirelessModemDownOff:
            case WirelessModemDownOn:
                return Direction.DOWN;

            case WirelessModemUpOff:
            case WirelessModemUpOn:
                return Direction.UP;

            default:
                return getBlockState().getValue(
                    BlockPeripheral.Properties.FACING
                );
        }
    }

    @Override
    public void setDirection(Direction direction)
    {
        BlockState state = getBlockState();

        if (direction == Direction.UP)
        {
            state = state
                .setValue(
                    BlockPeripheral.Properties.VARIANT,
                    BlockPeripheralVariant.WirelessModemUpOff
                )
                .setValue(
                    BlockPeripheral.Properties.FACING,
                    Direction.NORTH
                );
        }
        else if (direction == Direction.DOWN)
        {
            state = state
                .setValue(
                    BlockPeripheral.Properties.VARIANT,
                    BlockPeripheralVariant.WirelessModemDownOff
                )
                .setValue(
                    BlockPeripheral.Properties.FACING,
                    Direction.NORTH
                );
        }
        else
        {
            state = state
                .setValue(
                    BlockPeripheral.Properties.VARIANT,
                    BlockPeripheralVariant.WirelessModemOff
                )
                .setValue(
                    BlockPeripheral.Properties.FACING,
                    direction
                );
        }

        setWorldBlockState(state);
        updateAnim();
    }

    @Override
    protected void updateAnim()
    {
        boolean active = m_modem != null && m_modem.isActive();
        Direction direction = getDirection();
        BlockState state = getBlockState();
        BlockPeripheralVariant variant;

        switch (direction)
        {
            case UP:
                variant = active
                    ? BlockPeripheralVariant.WirelessModemUpOn
                    : BlockPeripheralVariant.WirelessModemUpOff;
                state = state.setValue(
                    BlockPeripheral.Properties.FACING,
                    Direction.NORTH
                );
                break;

            case DOWN:
                variant = active
                    ? BlockPeripheralVariant.WirelessModemDownOn
                    : BlockPeripheralVariant.WirelessModemDownOff;
                state = state.setValue(
                    BlockPeripheral.Properties.FACING,
                    Direction.NORTH
                );
                break;

            default:
                variant = active
                    ? BlockPeripheralVariant.WirelessModemOn
                    : BlockPeripheralVariant.WirelessModemOff;
                state = state.setValue(
                    BlockPeripheral.Properties.FACING,
                    direction
                );
                break;
        }

        state = state.setValue(
            BlockPeripheral.Properties.VARIANT,
            variant
        );

        if (state != getBlockState())
        {
            setWorldBlockState(state);
        }

        setAnim(active ? 1 : 0);
    }

    @Override
    protected ModemPeripheral createPeripheral()
    {
        return new Peripheral(this);
    }
}