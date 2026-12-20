package dragonshoard.computers.shared.peripheral.common;

import dragonshoard.computers.shared.peripheral.PeripheralType;
import dragonshoard.computers.shared.peripheral.cardsystem.TileMagneticReader;
import dragonshoard.computers.shared.peripheral.cardsystem.TileRFIDReader;
import dragonshoard.computers.shared.peripheral.cardsystem.TileRFIDWriter;
import dragonshoard.computers.shared.peripheral.diskdrive.TileDiskDrive;
//import dragonshoard.computers.shared.peripheral.lan.TileLANNIC;
import dragonshoard.computers.shared.peripheral.modem.TileWirelessModem;
import dragonshoard.computers.shared.peripheral.monitor.TileMonitor;
import dragonshoard.computers.shared.peripheral.printer.TilePrinter;
import dragonshoard.computers.shared.peripheral.speaker.TileSpeaker;
import dragonshoard.computers.shared.registry.BlockEntityRegistration;
import dragonshoard.computers.shared.util.DirectionUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockPeripheral extends BlockPeripheralBase
{
	
	//private static final VoxelShape RFID_WRITER_OCCLUSION =
		    //Shapes.box(0.0D, 0.0D, 0.0D, 1.0D, 0.5D, 1.0D);
	
	// RFID Writer occupies the bottom 9 pixels of its block space.
	private static final VoxelShape RFID_WRITER_SHAPE =
	    Block.box(0, 0, 0, 16, 9, 16);
	
    public static class Properties
    {
    	public static final DirectionProperty FACING =
    		    DirectionProperty.create("facing");

        public static final EnumProperty<BlockPeripheralVariant> VARIANT =
            EnumProperty.create("variant", BlockPeripheralVariant.class);
    }

    public BlockPeripheral()
    {
        super();

        registerDefaultState(defaultBlockState()
            .setValue(Properties.FACING, Direction.NORTH)
            .setValue(Properties.VARIANT, BlockPeripheralVariant.DiskDriveEmpty)
        );
    }

    @Override
    protected void createBlockStateDefinition(
        StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder)
    {
        builder.add(Properties.FACING, Properties.VARIANT);
    }

    @Override
    public BlockState getDefaultBlockState(
        PeripheralType type,
        Direction placedSide)
    {
        switch (type)
        {
            case WirelessModem:
            {
                Direction direction = placedSide.getOpposite();

                if (direction == Direction.DOWN)
                {
                    return defaultBlockState()
                        .setValue(Properties.VARIANT, BlockPeripheralVariant.WirelessModemDownOff)
                        .setValue(Properties.FACING, Direction.NORTH);
                }

                if (direction == Direction.UP)
                {
                    return defaultBlockState()
                        .setValue(Properties.VARIANT, BlockPeripheralVariant.WirelessModemUpOff)
                        .setValue(Properties.FACING, Direction.NORTH);
                }

                return defaultBlockState()
                    .setValue(Properties.VARIANT, BlockPeripheralVariant.WirelessModemOff)
                    .setValue(Properties.FACING, direction);
            }

            case Monitor:
                return defaultBlockState()
                    .setValue(Properties.VARIANT, BlockPeripheralVariant.Monitor);

            case Printer:
                return defaultBlockState()
                    .setValue(Properties.VARIANT, BlockPeripheralVariant.PrinterEmpty);

            case AdvancedMonitor:
                return defaultBlockState()
                    .setValue(Properties.VARIANT, BlockPeripheralVariant.AdvancedMonitor);

            case Speaker:
                return defaultBlockState()
                    .setValue(Properties.VARIANT, BlockPeripheralVariant.Speaker);
            case RFIDReader:
                return defaultBlockState()
                    .setValue(Properties.VARIANT, BlockPeripheralVariant.RFIDReader)
                    .setValue(
                        Properties.FACING,
                        placedSide.getAxis() == Direction.Axis.Y
                            ? Direction.NORTH
                            : placedSide
                    );
                
            case RFIDWriter:
                return defaultBlockState()
                    .setValue(Properties.VARIANT, BlockPeripheralVariant.RFIDWriter)
                    .setValue(
                        Properties.FACING,
                        placedSide.getAxis() == Direction.Axis.Y
                            ? Direction.NORTH
                            : placedSide
                    );
                
            case MagneticReader:
                return defaultBlockState()
                    .setValue(Properties.VARIANT, BlockPeripheralVariant.MagneticReader)
                    .setValue(
                        Properties.FACING,
                        placedSide.getAxis() == Direction.Axis.Y
                            ? Direction.NORTH
                            : placedSide
                    );
                
            case DiskDrive:
            default:
                return defaultBlockState()
                    .setValue(Properties.VARIANT, BlockPeripheralVariant.DiskDriveEmpty)
                    .setValue(
                        Properties.FACING,
                        placedSide.getAxis() == Direction.Axis.Y
                            ? Direction.NORTH
                            : placedSide
                    );
        }
    }

    @Override
    protected PeripheralType getPeripheralType(int damage)
    {
        switch (damage)
        {
            case 1:
                return PeripheralType.WirelessModem;
            case 2:
                return PeripheralType.Monitor;
            case 3:
                return PeripheralType.Printer;
            case 4:
                return PeripheralType.AdvancedMonitor;
            case 5:
                return PeripheralType.Speaker;
            case 6:
                return PeripheralType.RFIDReader;
            case 7:
                return PeripheralType.RFIDWriter;
            case 8:
                return PeripheralType.MagneticReader;
            case 0:
            default:
                return PeripheralType.DiskDrive;
        }
    }

    @Override
    public PeripheralType getPeripheralType(BlockState state)
    {
        return state.getValue(Properties.VARIANT).getPeripheralType();
    }

    /**
     * Updates the block's visual state using the associated block entity.
     *
     * This replaces the old getActualState() behaviour.
     * The rendering/model-data system must use this method.
     */
    public BlockState getVisualState(
        BlockState state,
        BlockGetter world,
        BlockPos pos)
    {
        BlockEntity blockEntity = world.getBlockEntity(pos);

        int animation = 0;
        Direction direction = state.getValue(Properties.FACING);

        if (blockEntity instanceof TilePeripheralBase peripheral)
        {
            animation = peripheral.getAnim();
            direction = peripheral.getDirection();
        }

        PeripheralType type = getPeripheralType(state);

        switch (type)
        {
            case DiskDrive:
            {
                state = state.setValue(Properties.FACING, direction);

                switch (animation)
                {
                    case 1:
                        return state.setValue(
                            Properties.VARIANT,
                            BlockPeripheralVariant.DiskDriveInvalid
                        );

                    case 2:
                        return state.setValue(
                            Properties.VARIANT,
                            BlockPeripheralVariant.DiskDriveFull
                        );

                    default:
                        return state.setValue(
                            Properties.VARIANT,
                            BlockPeripheralVariant.DiskDriveEmpty
                        );
                }
            }

            case Printer:
            {
                state = state.setValue(Properties.FACING, direction);

                switch (animation)
                {
                    case 1:
                        return state.setValue(
                            Properties.VARIANT,
                            BlockPeripheralVariant.PrinterTopFull
                        );

                    case 2:
                        return state.setValue(
                            Properties.VARIANT,
                            BlockPeripheralVariant.PrinterBottomFull
                        );

                    case 3:
                        return state.setValue(
                            Properties.VARIANT,
                            BlockPeripheralVariant.PrinterBothFull
                        );

                    default:
                        return state.setValue(
                            Properties.VARIANT,
                            BlockPeripheralVariant.PrinterEmpty
                        );
                }
            }

            case WirelessModem:
            {
                switch (direction)
                {
                    case UP:
                        return state
                            .setValue(Properties.FACING, Direction.NORTH)
                            .setValue(
                                Properties.VARIANT,
                                animation == 0
                                    ? BlockPeripheralVariant.WirelessModemUpOff
                                    : BlockPeripheralVariant.WirelessModemUpOn
                            );

                    case DOWN:
                        return state
                            .setValue(Properties.FACING, Direction.NORTH)
                            .setValue(
                                Properties.VARIANT,
                                animation == 0
                                    ? BlockPeripheralVariant.WirelessModemDownOff
                                    : BlockPeripheralVariant.WirelessModemDownOn
                            );

                    default:
                        return state
                            .setValue(Properties.FACING, direction)
                            .setValue(
                                Properties.VARIANT,
                                animation == 0
                                    ? BlockPeripheralVariant.WirelessModemOff
                                    : BlockPeripheralVariant.WirelessModemOn
                            );
                }
            }
            
            case Speaker:
                return state.setValue(Properties.FACING, direction);

            case Monitor:
            case AdvancedMonitor:
            {
                if (!(blockEntity instanceof TileMonitor monitor))
                {
                    return state;
                }

                Direction front = monitor.getFront();
                direction = monitor.getDirection();

                int xIndex = monitor.getXIndex();
                int yIndex = monitor.getYIndex();
                int width = monitor.getWidth();
                int height = monitor.getHeight();

                BlockPeripheralVariant baseVariant;

                if (front == Direction.UP)
                {
                    baseVariant = type == PeripheralType.AdvancedMonitor
                        ? BlockPeripheralVariant.AdvancedMonitorUp
                        : BlockPeripheralVariant.MonitorUp;
                }
                else if (front == Direction.DOWN)
                {
                    baseVariant = type == PeripheralType.AdvancedMonitor
                        ? BlockPeripheralVariant.AdvancedMonitorDown
                        : BlockPeripheralVariant.MonitorDown;
                }
                else
                {
                    baseVariant = type == PeripheralType.AdvancedMonitor
                        ? BlockPeripheralVariant.AdvancedMonitor
                        : BlockPeripheralVariant.Monitor;
                }

                int subType;

                if (width == 1 && height == 1)
                {
                    subType = 0;
                }
                else if (height == 1)
                {
                    if (xIndex == 0)
                    {
                        subType = 1;
                    }
                    else if (xIndex == width - 1)
                    {
                        subType = 3;
                    }
                    else
                    {
                        subType = 2;
                    }
                }
                else if (width == 1)
                {
                    if (yIndex == 0)
                    {
                        subType = 6;
                    }
                    else if (yIndex == height - 1)
                    {
                        subType = 4;
                    }
                    else
                    {
                        subType = 5;
                    }
                }
                else
                {
                    if (xIndex == 0)
                    {
                        subType = 7;
                    }
                    else if (xIndex == width - 1)
                    {
                        subType = 9;
                    }
                    else
                    {
                        subType = 8;
                    }

                    if (yIndex == 0)
                    {
                        subType += 6;
                    }
                    else if (yIndex < height - 1)
                    {
                        subType += 3;
                    }
                }

                int variantIndex = baseVariant.ordinal() + subType;
                BlockPeripheralVariant[] variants = BlockPeripheralVariant.values();

                if (variantIndex >= 0 && variantIndex < variants.length)
                {
                    state = state.setValue(
                        Properties.VARIANT,
                        variants[variantIndex]
                    );
                }
                

                return state.setValue(Properties.FACING, direction);
            }

            default:
                return state.setValue(Properties.FACING, direction);
        }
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

        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (!(blockEntity instanceof TilePeripheralBase peripheral))
        {
            return;
        }

        PeripheralType type = getPeripheralType(state);

        switch (type)
        {
            case Speaker:
            case DiskDrive:
            case Printer:
            {
                Direction direction = DirectionUtil.fromEntityRot(placer).getOpposite();
                setDirection(level, pos, direction);

                if (stack.hasCustomHoverName())
                {
                    peripheral.setLabel(stack.getHoverName().getString());
                }

                break;
            }

            case Monitor:
            case AdvancedMonitor:
            {
                if (blockEntity instanceof TileMonitor monitor)
                {
                    Direction direction = DirectionUtil.fromEntityRot(placer).getOpposite();

                    int dir = direction.get3DDataValue();

                    if (placer.getXRot() > 66.5F)
                    {
                        dir += 12;
                    }
                    else if (placer.getXRot() < -66.5F)
                    {
                        dir += 6;
                    }

                    if (!level.isClientSide)
                    {
                        monitor.contractNeighbours();
                    }

                    monitor.setDir(dir);

                    if (!level.isClientSide)
                    {
                        monitor.contract();
                        monitor.expand();
                    }
                }

                break;
            }
            
            default:
                break;
        }
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
        Level level,
        BlockState state,
        BlockEntityType<T> type
    )
    {
        if (type == BlockEntityRegistration.WIRELESS_MODEM.get())
        {
            return (tickLevel, pos, blockState, blockEntity) ->
            {
                if (!tickLevel.isClientSide
                    && blockEntity instanceof TileWirelessModem modem)
                {
                    modem.tick();
                }
            };
        }
        /*
        if (type == BlockEntityRegistration.LAN_NIC.get())
        {
            return (tickLevel, pos, blockState, blockEntity) ->
            {
                if (!tickLevel.isClientSide
                    && blockEntity instanceof TileLANNIC nic)
                {
                    nic.tick();
                }
            };
        }
        */
        if (type == BlockEntityRegistration.MAGNETIC_READER.get())
        {
            return (tickLevel, pos, blockState, blockEntity) ->
            {
                if (!tickLevel.isClientSide
                    && blockEntity instanceof TileMagneticReader reader)
                {
                    reader.tick();
                }
            };
        }
        
        if (type == BlockEntityRegistration.RFID_WRITER.get())
        {
            return (tickLevel, pos, blockState, blockEntity) ->
            {
                if (blockEntity instanceof TileRFIDWriter writer)
                {
                    writer.tick();
                }
            };
        }
        
        if (type == BlockEntityRegistration.RFID_READER.get())
        {
            return (tickLevel, pos, blockState, blockEntity) ->
            {
                if (!tickLevel.isClientSide
                    && blockEntity instanceof TileRFIDReader reader)
                {
                    reader.tick();
                }
            };
        }

        if (type == BlockEntityRegistration.MONITOR.get())
        {
            return (tickLevel, pos, blockState, blockEntity) ->
            {
                if (!tickLevel.isClientSide
                    && blockEntity instanceof TileMonitor monitor)
                {
                    monitor.tick();
                }
            };
        }

        if (type == BlockEntityRegistration.SPEAKER.get())
        {
            return (tickLevel, pos, blockState, blockEntity) ->
            {
                if (!tickLevel.isClientSide
                    && blockEntity instanceof TileSpeaker speaker)
                {
                    speaker.tick();
                }
            };
        }

        return null;
    }

    /**
     * A mounted modem is a thin model attached to the neighbouring block.
     * Its model shape must not be used to occlude that block's face or
     * nearby terrain faces.
     */

    @Override
    public VoxelShape getOcclusionShape(
        BlockState state,
        BlockGetter level,
        BlockPos pos
    )
    {
        PeripheralType type = getPeripheralType(state);

        if (type == PeripheralType.RFIDWriter)
        {
            return RFID_WRITER_SHAPE;
        }

        if (type == PeripheralType.WirelessModem)
        {
            return Shapes.empty();
        }

        return super.getOcclusionShape(state, level, pos);
    }

    @Override
    public boolean propagatesSkylightDown(
        BlockState state,
        BlockGetter level,
        BlockPos pos
    )
    {
        if (getPeripheralType(state) == PeripheralType.RFIDWriter)
        {
            return true;
        }

        return !isFaceSturdy(state, level, pos, Direction.UP);
    }
    
    @Override
    public float getShadeBrightness(
        BlockState state,
        BlockGetter level,
        BlockPos pos
    )
    {
        if (getPeripheralType(state) == PeripheralType.RFIDWriter)
        {
            return 1.0F;
        }

        return super.getShadeBrightness(state, level, pos);
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.MODEL;
    }
    
    @Override
    protected boolean shouldRememberPlacementDirection(ItemStack stack)
    {
        return false;
    }
    
    @Override
    protected TilePeripheralBase createTile(
        PeripheralType type,
        BlockPos pos,
        BlockState state
    )
    {
        switch (type)
        {
            case WirelessModem:
                return new TileWirelessModem(pos, state);

            case Monitor:
            case AdvancedMonitor:
                return new TileMonitor(
                    BlockEntityRegistration.MONITOR.get(),
                    pos,
                    state
                );

            case Printer:
                return new TilePrinter(
                    BlockEntityRegistration.PRINTER.get(),
                    pos,
                    state
                );

            case Speaker:
                return new TileSpeaker(
                    BlockEntityRegistration.SPEAKER.get(),
                    pos,
                    state
                );
                
            case RFIDReader:
                return new TileRFIDReader(
                    BlockEntityRegistration.RFID_READER.get(),
                    pos,
                    state
                );
                
            case RFIDWriter:
                return new TileRFIDWriter(
                    BlockEntityRegistration.RFID_WRITER.get(),
                    pos,
                    state
                );
                
            case MagneticReader:
                return new TileMagneticReader(
                    BlockEntityRegistration.MAGNETIC_READER.get(),
                    pos,
                    state
                );
                /*
            case LANNIC:
                return new TileLANNIC(
                    BlockEntityRegistration.LAN_NIC.get(),
                    pos,
                    state
                );
				*/
            case DiskDrive:
            default:
                return new TileDiskDrive(
                    BlockEntityRegistration.DISK_DRIVE.get(),
                    pos,
                    state
                );
        }
    }
    
    @Override
    protected VoxelShape getFallbackCollisionShape(
        BlockState state,
        BlockGetter level,
        BlockPos pos,
        CollisionContext context)
    {
        PeripheralType type = getPeripheralType(state);

        if (type == PeripheralType.WirelessModem)
        {
            Direction direction = state.getValue(Properties.FACING);

            AABB bounds;

            switch (direction)
            {
                case NORTH:
                    bounds = new AABB(
                        0.125, 0.125, 0.0,
                        0.875, 0.875, 0.1875
                    );
                    break;

                case SOUTH:
                    bounds = new AABB(
                        0.125, 0.125, 0.8125,
                        0.875, 0.875, 1.0
                    );
                    break;

                case WEST:
                    bounds = new AABB(
                        0.0, 0.125, 0.125,
                        0.1875, 0.875, 0.875
                    );
                    break;

                case EAST:
                    bounds = new AABB(
                        0.8125, 0.125, 0.125,
                        1.0, 0.875, 0.875
                    );
                    break;

                default:
                    return Shapes.block();
            }

            return Shapes.create(bounds);
        }

        return super.getFallbackCollisionShape(
            state,
            level,
            pos,
            context
        );
    }
}