package dragonshoard.computers.shared.peripheral.speaker;

import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.shared.peripheral.common.TilePeripheralBase;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class TileSpeaker extends TilePeripheralBase
{
    public static final int MIN_TICKS_BETWEEN_SOUNDS = 1;

    private final SpeakerPeripheral m_peripheral;

    public TileSpeaker(
        BlockEntityType<?> type,
        BlockPos pos,
        BlockState state
    )
    {
        super(type, pos, state);
        m_peripheral = new SpeakerPeripheral(this);
    }

    @Override
    public synchronized void update()
    {
        m_peripheral.update();
        super.update();
    }

    @Override
    @Nullable
    public IPeripheral getPeripheral(Direction side)
    {
        return m_peripheral;
    }
}