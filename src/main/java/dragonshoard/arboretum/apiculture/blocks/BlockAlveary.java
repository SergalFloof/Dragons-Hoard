package dragonshoard.arboretum.apiculture.blocks;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;

import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.core.IStateMapperRegister;
import dragonshoard.arboretum.apiculture.multiblock.IAlvearyControllerInternal;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyFan;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyFrame;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyHatchery;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyHeater;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyHygroregulator;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyLighting;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyMutator;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyPlain;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyRainShield;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearySieve;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyStabiliser;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyStimulator;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearySwarmer;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyTransmission;
import dragonshoard.arboretum.apiculture.network.packets.PacketAlvearyChange;
import dragonshoard.arboretum.core.blocks.BlockStructure;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.arboretum.registration.BlockEntityRegistration;
import dragonshoard.core.world.CoreBlockEntityUtil;


public abstract class BlockAlveary extends BlockStructure
        implements IStateMapperRegister {

    private static final EnumProperty<State> STATE =
            EnumProperty.create("state", State.class);

    private static final EnumProperty<AlvearyPlainType> PLAIN_TYPE =
            EnumProperty.create("type", AlvearyPlainType.class);

    private enum State implements StringRepresentable {
        ON,
        OFF;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ENGLISH);
        }
    }

    private enum AlvearyPlainType implements StringRepresentable {
        NORMAL,
        ENTRANCE,
        ENTRANCE_LEFT,
        ENTRANCE_RIGHT;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ENGLISH);
        }
    }

    public static Map<BlockAlvearyType, BlockAlveary> create() {
        Map<BlockAlvearyType, BlockAlveary> blockMap =
                new EnumMap<>(BlockAlvearyType.class);

        for (BlockAlvearyType type : BlockAlvearyType.VALUES) {
            BlockAlveary block = new BlockAlveary() {
                @Override
                public BlockAlvearyType getAlvearyType() {
                    return type;
                }
            };

            blockMap.put(type, block);
        }

        return blockMap;
    }

    public BlockAlveary() {
        super(BlockBehaviour.Properties.of()
                .strength(1.0F)
                .sound(SoundType.WOOD)
                .noOcclusion());

        BlockAlvearyType alvearyType = getAlvearyType();
        BlockState defaultState = stateDefinition.any();

        if (alvearyType == BlockAlvearyType.PLAIN) {
            defaultState = defaultState.setValue(
                    PLAIN_TYPE,
                    AlvearyPlainType.NORMAL
            );
        } else if (alvearyType.activatable) {
            defaultState = defaultState.setValue(STATE, State.OFF);
        }

        registerDefaultState(defaultState);
    }

    public abstract BlockAlvearyType getAlvearyType();

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder
    ) {
        BlockAlvearyType alvearyType = getAlvearyType();

        if (alvearyType == BlockAlvearyType.PLAIN) {
            builder.add(PLAIN_TYPE);
        } else if (alvearyType.activatable) {
            builder.add(STATE);
        }
    }

    /**
     * Updates the plain Alveary's entrance texture after multiblock assembly.
     * In older versions this was calculated by getActualState; modern block
     * states need to be updated explicitly so the model can reflect assembly.
     */
    public static void updateVisualState(Level level, BlockPos pos, boolean assembled, int topY) {
        BlockState state = level.getBlockState(pos);

        if (!(state.getBlock() instanceof BlockAlveary block)
                || block.getAlvearyType() != BlockAlvearyType.PLAIN) {
            return;
        }

        // Only the top layer of the assembled Alveary uses entrance textures.
        // Plain blocks in the lower two layers must keep their normal appearance.
        if (assembled && pos.getY() != topY) {
            return;
        }

        AlvearyPlainType plainType = AlvearyPlainType.NORMAL;

        if (assembled) {
            List<Direction> touching = new ArrayList<>();

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockState neighbor = level.getBlockState(pos.relative(direction));

                if (neighbor.getBlock() instanceof BlockAlveary) {
                    touching.add(direction);
                }
            }

            if (touching.size() == 3) {
                plainType = AlvearyPlainType.ENTRANCE;
            } else if (touching.size() == 2) {
                boolean leftEntrance =
                        touching.contains(Direction.SOUTH) && touching.contains(Direction.EAST)
                        || touching.contains(Direction.NORTH) && touching.contains(Direction.WEST);

                plainType = leftEntrance
                        ? AlvearyPlainType.ENTRANCE_LEFT
                        : AlvearyPlainType.ENTRANCE_RIGHT;
            }
        }

        if (state.getValue(PLAIN_TYPE) != plainType) {
            level.setBlock(pos, state.setValue(PLAIN_TYPE, plainType), Block.UPDATE_CLIENTS);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (getAlvearyType()) {
            case PLAIN -> new TileAlvearyPlain(
                    BlockEntityRegistration.ALVEARY_PLAIN.get(),
                    pos,
                    state
            );
            case FAN -> new TileAlvearyFan(
                    BlockEntityRegistration.ALVEARY_FAN.get(),
                    pos,
                    state
            );
            case HEATER -> new TileAlvearyHeater(
                    BlockEntityRegistration.ALVEARY_HEATER.get(),
                    pos,
                    state
            );
            case HYGRO -> new TileAlvearyHygroregulator(
                    BlockEntityRegistration.ALVEARY_HYGRO.get(),
                    pos,
                    state
            );
            case SIEVE -> new TileAlvearySieve(
                    BlockEntityRegistration.ALVEARY_SIEVE.get(),
                    pos,
                    state
            );
            case STABILISER -> new TileAlvearyStabiliser(
                    BlockEntityRegistration.ALVEARY_STABILISER.get(),
                    pos,
                    state
            );
            case SWARMER -> new TileAlvearySwarmer(
                    BlockEntityRegistration.ALVEARY_SWARMER.get(),
                    pos,
                    state
            );
            case RAIN_SHIELD -> new TileAlvearyRainShield(
                    BlockEntityRegistration.ALVEARY_RAIN_SHIELD.get(),
                    pos,
                    state
            );
            case LIGHTING -> new TileAlvearyLighting(
                    BlockEntityRegistration.ALVEARY_LIGHTING.get(),
                    pos,
                    state
            );
            case MUTATOR -> new TileAlvearyMutator(
                    BlockEntityRegistration.ALVEARY_MUTATOR.get(),
                    pos,
                    state
            );
            case FRAME -> new TileAlvearyFrame(
                    BlockEntityRegistration.ALVEARY_FRAME.get(),
                    pos,
                    state
            );
            case STIMULATOR -> new TileAlvearyStimulator(
                    BlockEntityRegistration.ALVEARY_STIMULATOR.get(),
                    pos,
                    state
            );
            case HATCHERY -> new TileAlvearyHatchery(
                    BlockEntityRegistration.ALVEARY_HATCHERY.get(),
                    pos,
                    state
            );
            case TRANSMISSION -> new TileAlvearyTransmission(
                    BlockEntityRegistration.ALVEARY_TRANSMISSION.get(),
                    pos,
                    state
            );
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState();
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockState getAppearance(
            BlockState state,
            BlockAndTintGetter level,
            BlockPos pos,
            Direction side,
            @Nullable BlockState queryState,
            @Nullable BlockPos queryPos
    ) {
        return state;
    }

    @Override
    public void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block block,
            BlockPos fromPos,
            boolean isMoving
    ) {
        if (level.isClientSide) {
            return;
        }

        BlockState changedState = level.getBlockState(fromPos);
        logNeighborUpdate(level, pos, fromPos, block, changedState);

        CoreBlockEntityUtil.actOnTile(
                level,
                pos,
                dragonshoard.arboretum.apiculture.multiblock.TileAlveary.class,
                tileAlveary -> {
                    IAlvearyControllerInternal alveary =
                            tileAlveary.getMultiblockLogic().getController();

                    if (alveary == null) {
                        logControllerCheck(level, pos, "tile_found=true controller=null");
                    } else {
                        BlockPos referenceCoord = alveary.getReferenceCoord();
                        logControllerCheck(
                                level,
                                pos,
                                "tile_found=true controller=" + alveary.getClass().getName()
                                        + " reference=" + referenceCoord
                                        + " action=reassemble"
                        );

                        alveary.reassemble();

                        NetworkUtil.sendNetworkPacket(
                                new PacketAlvearyChange(referenceCoord),
                                referenceCoord,
                                level
                        );
                    }
                }
        );
    }

    private static void logControllerCheck(
            Level level,
            BlockPos alvearyPos,
            String result) {
        String message = String.format(
                "%s | event=controller_check | thread=%s | dimension=%s | alveary_pos=%s | %s%n",
                Instant.now(),
                Thread.currentThread().getName(),
                level.dimension().location(),
                alvearyPos,
                result
        );

        Path logFile = FMLPaths.GAMEDIR.get()
                .resolve("logs")
                .resolve("arboretum-alveary-debug.log");

        try {
            Files.createDirectories(logFile.getParent());
            Files.writeString(
                    logFile,
                    message,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException exception) {
            dragonshoard.core.util.Log.error(
                    "Could not write Alveary controller diagnostics to " + logFile);
        }
    }

    private static void logNeighborUpdate(
            Level level,
            BlockPos alvearyPos,
            BlockPos changedPos,
            Block changedBlock,
            BlockState changedState) {

        String message = String.format(
                "%s | event=neighbor_changed | thread=%s | dimension=%s | alveary_pos=%s | changed_pos=%s | changed_block_argument=%s | actual_changed_state=%s | actual_changed_block=%s%n",
                Instant.now(),
                Thread.currentThread().getName(),
                level.dimension().location(),
                alvearyPos,
                changedPos,
                net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(changedBlock),
                changedState,
                net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(changedState.getBlock())
        );

        Path logFile = FMLPaths.GAMEDIR.get()
                .resolve("logs")
                .resolve("arboretum-alveary-debug.log");

        try {
            Files.createDirectories(logFile.getParent());
            Files.writeString(
                    logFile,
                    message,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException exception) {
            dragonshoard.core.util.Log.error(
                    "Could not write Alveary neighbor diagnostics to " + logFile);
        }
    }

    @Override
    public boolean isPathfindable(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            PathComputationType type
    ) {
        return false;
    }

   

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerStateMapper() {
        // Legacy state mapper registration is no longer used in 1.20.1.
    }
}