package dragonshoard.computers.shared.computer.blocks;

import dragonshoard.computers.shared.computer.core.ComputerFamily;
import dragonshoard.computers.shared.registry.BlockEntityRegistration;
import dragonshoard.computers.shared.util.DirectionUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class BlockCommandComputer extends BlockComputerBase
{
    public static class Properties
    {
        public static final DirectionProperty FACING =
            BlockStateProperties.HORIZONTAL_FACING;

        public static final EnumProperty<ComputerState> STATE =
            EnumProperty.create("state", ComputerState.class);
    }

    public BlockCommandComputer()
    {
        super(BlockBehaviour.Properties.of()
            .strength(-1.0F, 3_600_000.0F));

        registerDefaultState(stateDefinition.any()
            .setValue(Properties.FACING, Direction.NORTH)
            .setValue(Properties.STATE, ComputerState.Off));
    }

    @Override
    protected void createBlockStateDefinition(
        StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder
    )
    {
        builder.add(Properties.FACING, Properties.STATE);
    }

    @Override
    protected BlockState getDefaultBlockState(
        ComputerFamily family,
        Direction placedSide
    )
    {
        if (placedSide.getAxis() != Direction.Axis.Y)
        {
            return defaultBlockState().setValue(
                Properties.FACING,
                placedSide
            );
        }

        return defaultBlockState();
    }

    @Override
    public ComputerFamily getFamily(int damage)
    {
        return ComputerFamily.Command;
    }

    @Override
    public ComputerFamily getFamily(BlockState state)
    {
        return ComputerFamily.Command;
    }

    @Override
    protected TileCommandComputer createTile(
        BlockPos pos,
        BlockState state,
        ComputerFamily family
    )
    {
        return new TileCommandComputer(
            BlockEntityRegistration.COMMAND_COMPUTER.get(),
            pos,
            state
        );
    }

    @Override
    public void setPlacedBy(
        Level level,
        BlockPos pos,
        BlockState state,
        LivingEntity placer,
        ItemStack stack
    )
    {
        super.setPlacedBy(level, pos, state, placer, stack);

        if (placer != null)
        {
        	setDirection(
        		    level,
        		    pos,
        		    DirectionUtil.fromEntityRot(placer).getOpposite()
        
            );
        }
    }
}