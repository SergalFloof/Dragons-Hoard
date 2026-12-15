package dragonshoard.forestry.core.machines;

import com.google.common.base.Preconditions;
import java.util.function.Supplier;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import dragonshoard.core.world.CoreBlockEntityUtil;
import dragonshoard.forestry.core.machines.component.IRender;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.FluidUtil;

import javax.annotation.Nullable;


public class BlockMachine extends Block implements IBlockMachine, EntityBlock {

    public static final IntegerProperty MACHINE_TYPE =
            IntegerProperty.create("machine_type", 0, 15);

    private final MachineGroup group;
    private Supplier<BlockEntityType<TileEntityMachine>> blockEntityType;

    public BlockMachine(MachineGroup group, String blockName) {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(1.5F));

        this.group = group;

        this.registerDefaultState(
                this.stateDefinition.any().setValue(MACHINE_TYPE, 0)
        );
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder
    ) {
        builder.add(MACHINE_TYPE);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return false;
    }

    @Override
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 0;
    }

    @Nullable
    private MachinePackage getPackage(int metadata) {
        return this.group.getPackage(metadata);
    }

    @Override
    public String getMachineName(int metadata) {
        MachinePackage machinePackage = this.getPackage(metadata);
        return machinePackage == null
                ? dragonshoard.forestry.core.utils.Translator.translateToLocal("dragonshoard.forestry.machine.unnamed")
                : machinePackage.getDisplayName();
    }

    @Override
    public BlockState getStateForPlacement(
            net.minecraft.world.item.context.BlockPlaceContext context
    ) {
        ItemStack stack = context.getItemInHand();
        int metadata = ItemMachine.getMachineType(stack);

        return this.defaultBlockState().setValue(
                MACHINE_TYPE,
                Math.max(0, Math.min(15, metadata))
        );
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos pos,
            BlockState state,
            @Nullable LivingEntity placer,
            ItemStack stack
    ) {
        super.setPlacedBy(level, pos, state, placer, stack);

        if (level.isClientSide) {
            return;
        }

        IMachine machine = Machine.getMachine(level.getBlockEntity(pos));

        if (machine == null) {
            return;
        }

        if (placer instanceof Player player) {
            machine.setOwner(player.getGameProfile());
        }
    }

    @Override
    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(
            BlockPos pos,
            BlockState state
    ) {
        if (blockEntityType == null) {
            MachinePackage machinePackage =
                    this.group.getPackage(state.getValue(MACHINE_TYPE));

            if (machinePackage == null) {
                machinePackage = this.group.getPackage(0);
            }

            return machinePackage == null
                    ? null
                    : machinePackage.createTileEntity();
        }

        return createMachineBlockEntity(
                blockEntityType.get(),
                pos,
                state
        );
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        net.minecraft.world.level.block.entity.BlockEntity blockEntity =
                level.getBlockEntity(pos);

        if (blockEntity != null) {
            Direction facing = hit.getDirection();

            if (!player.isShiftKeyDown()) {
                if (FluidUtil.interactWithFluidHandler(
                        player,
                        hand,
                        level,
                        pos,
                        facing
                )) {
                    return InteractionResult.SUCCESS;
                }
            }

            if (blockEntity instanceof TileEntityMachine tileEntityMachine) {
                Machine machine = tileEntityMachine.getMachine();

                machine.onRightClick(
                        level,
                        pos,
                        state,
                        player,
                        hand,
                        facing,
                        (float) (hit.getLocation().x - pos.getX()),
                        (float) (hit.getLocation().y - pos.getY()),
                        (float) (hit.getLocation().z - pos.getZ())
                );
            }
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void playerDestroy(
            Level level,
            Player player,
            BlockPos pos,
            BlockState state,
            @Nullable net.minecraft.world.level.block.entity.BlockEntity blockEntity,
            ItemStack tool
    ) {
        if (!level.isClientSide) {
            TileEntityMachine machineEntity =
            		CoreBlockEntityUtil.getTile(level, pos, TileEntityMachine.class);

            if (machineEntity != null) {
                machineEntity.onBlockDestroy();
            }
        }

        super.playerDestroy(level, player, pos, state, blockEntity, tool);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void animateTick(
            BlockState state,
            Level level,
            BlockPos pos,
            RandomSource random
    ) {
        if (level.isLoaded(pos)) {
            IMachine machine = Machine.getMachine(level.getBlockEntity(pos));

            if (machine != null) {
                for (IRender.RandomDisplayTick render :
                        machine.getInterfaces(IRender.RandomDisplayTick.class)) {
                    render.onRandomDisplayTick(level, pos, random);
                }
            }
        }
    }

    public String getMachineInformation(int metadata) {
        MachinePackage machinePackage = this.getPackage(metadata);
        return machinePackage != null
                ? machinePackage.getInformation()
                : "";
    }
    public MachineGroup getGroup() {
        return this.group;
    }

    public int getMachineType(BlockState state) {
        return state.getValue(MACHINE_TYPE);
    }
    public void setBlockEntityType(
            Supplier<BlockEntityType<TileEntityMachine>> blockEntityType
    ) {
        this.blockEntityType = blockEntityType;
    }
    public TileEntityMachine createMachineBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        MachinePackage machinePackage =
                this.group.getPackage(state.getValue(MACHINE_TYPE));

        if (machinePackage == null) {
            machinePackage = this.group.getPackage(0);
            Preconditions.checkNotNull(
                    machinePackage,
                    "Machine has no packages %s",
                    this
            );
        }

        return machinePackage.createTileEntity(type, pos, state);
    }
    
    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> blockEntityType
    ) {
        if (level.isClientSide
                || this.blockEntityType == null
                || blockEntityType != this.blockEntityType.get()) {
            return null;
        }

        return (tickLevel, pos, tickState, blockEntity) -> {
            if (blockEntity instanceof TileEntityMachine machine) {
                machine.tickMachine();
            }
        };
    }
}