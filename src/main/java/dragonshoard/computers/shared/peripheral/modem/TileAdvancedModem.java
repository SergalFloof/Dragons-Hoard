package dragonshoard.computers.shared.peripheral.modem;

import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.shared.registry.BlockEntityRegistration;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nonnull;

public class TileAdvancedModem extends TileModemBase
{
    private static class Peripheral extends WirelessModemPeripheral
    {
        private final TileModemBase m_entity;

        public Peripheral(TileModemBase entity)
        {
            super(true);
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
        public boolean equals(IPeripheral other)
        {
            if (other instanceof Peripheral)
            {
                Peripheral otherModem = (Peripheral) other;
                return otherModem.m_entity == m_entity;
            }

            return false;
        }
    }

    public TileAdvancedModem(
        BlockPos pos,
        net.minecraft.world.level.block.state.BlockState state
    )
    {
        super(
            BlockEntityRegistration.ADVANCED_MODEM.get(),
            pos,
            state
        );
    }

    @Override
    public Direction getDirection()
    {
        return getBlockState().getValue(
            BlockAdvancedModem.Properties.FACING
        );
    }

    @Override
    public void setDirection(Direction direction)
    {
        setWorldBlockState(
            getBlockState().setValue(
                BlockAdvancedModem.Properties.FACING,
                direction
            )
        );
    }

    @Override
    protected void updateAnim()
    {
        boolean active = m_modem != null && m_modem.isActive();
        BlockState state = getBlockState();

        if (state.getValue(BlockAdvancedModem.Properties.ON) != active)
        {
            setWorldBlockState(
                state.setValue(BlockAdvancedModem.Properties.ON, active)
            );
        }

        setAnim(active ? 1 : 0);
    }

    @Override
    protected ModemPeripheral createPeripheral()
    {
        return new Peripheral(this);
    }
}