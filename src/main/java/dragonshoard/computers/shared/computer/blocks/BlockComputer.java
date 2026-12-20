package dragonshoard.computers.shared.computer.blocks;

import dragonshoard.computers.shared.computer.core.ComputerFamily;
import dragonshoard.computers.shared.computer.core.IComputer;
import dragonshoard.computers.shared.computer.items.ItemComputer;
import dragonshoard.computers.shared.registry.BlockEntityRegistration;
import dragonshoard.computers.shared.util.DirectionUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class BlockComputer extends BlockComputerBase
{
    public static class Properties
    {
        public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
        public static final BooleanProperty ADVANCED = BooleanProperty.create("advanced");
        public static final EnumProperty<ComputerState> STATE =
            EnumProperty.create("state", ComputerState.class);
    }

    public BlockComputer()
    {
        super(BlockBehaviour.Properties.of()
            .strength(2.0f));

        registerDefaultState(stateDefinition.any()
            .setValue(Properties.FACING, Direction.NORTH)
            .setValue(Properties.ADVANCED, false)
            .setValue(Properties.STATE, ComputerState.Off));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder)
    {
        builder.add(Properties.FACING, Properties.ADVANCED, Properties.STATE);
    }

    @Override
    protected BlockState getDefaultBlockState(ComputerFamily family, Direction placedSide)
    {
        BlockState state = defaultBlockState();

        if (placedSide.getAxis() != Direction.Axis.Y)
        {
            state = state.setValue(Properties.FACING, placedSide);
        }

        switch (family)
        {
            case Advanced:
                return state.setValue(Properties.ADVANCED, true);

            case Normal:
            default:
                return state.setValue(Properties.ADVANCED, false);
        }
    }

    /**
     * Determines the computer's displayed state from its computer instance.
     *
     * The old getActualState method no longer exists in modern Minecraft.
     * The block entity will need to update the STATE property when its
     * computer changes state.
     */
    public BlockState getComputerState(BlockState state, BlockGetter world, BlockPos pos)
    {
        if (world.getBlockEntity(pos) instanceof IComputerTile computerTile)
        {
            IComputer computer = computerTile.getComputer();

            if (computer != null && computer.isOn())
            {
                return state.setValue(
                    Properties.STATE,
                    computer.isCursorDisplayed()
                        ? ComputerState.Blinking
                        : ComputerState.On
                );
            }
        }

        return state.setValue(Properties.STATE, ComputerState.Off);
    }

    @Override
    public ComputerFamily getFamily(int damage)
    {
        Item item = asItem();

        if (item instanceof ItemComputer computerItem)
        {
            return computerItem.getFamily(damage);
        }

        return ComputerFamily.Normal;
    }

    @Override
    public ComputerFamily getFamily(BlockState state)
    {
        return state.getValue(Properties.ADVANCED)
            ? ComputerFamily.Advanced
            : ComputerFamily.Normal;
    }

    @Override
    protected TileComputer createTile(
        BlockPos pos,
        BlockState state,
        ComputerFamily family
    )
    {
        return new TileComputer(
            BlockEntityRegistration.COMPUTER.get(),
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
        ItemStack stack)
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