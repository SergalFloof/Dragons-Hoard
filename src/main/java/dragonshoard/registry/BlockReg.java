package dragonshoard.registry;

import java.util.function.Supplier;

import dragonshoard.DragonsHoard;
import dragonshoard.core.block.BlockMarkerPath;
import dragonshoard.core.block.BlockMarkerVolume;
import dragonshoard.misc.chunkloader.block.BlockChunkLoader;
import dragonshoard.misc.pipes.block.BlockPipeHolder;
import dragonshoard.misc.pump.block.BlockPump;
import dragonshoard.misc.pump.block.BlockTube;
import dragonshoard.misc.quarry.block.BlockQuarry;
import dragonshoard.misc.quarry.block.BlockQuarryFrame;
import dragonshoard.misc.tank.block.BlockTank;
import dragonshoard.pistons.blocks.ExtendedPistonBlock;
import dragonshoard.pistons.blocks.GravitationalPiston;
import dragonshoard.pistons.blocks.MovingBlock;
import dragonshoard.pistons.blocks.PistonExtension;
import dragonshoard.pistons.blocks.PistonRod;
import dragonshoard.pistons.blocks.SuperPiston;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class BlockReg {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(
                    ForgeRegistries.BLOCKS,
                    DragonsHoard.MOD_ID
            );

    private BlockReg() {
    }

    private static RegistryObject<Block> register(
            String name,
            Supplier<? extends Block> factory) {

        return BLOCKS.register(name, factory);
    }

    // Piston utility blocks

    public static final RegistryObject<Block> PISTON_EXTENSION =
            register(
                    "piston_extension",
                    () -> new PistonExtension("PistonsExtension")
            );

    public static final RegistryObject<Block> PISTON_ROD =
            register(
                    "piston_rod",
                    () -> new PistonRod("PistonsRod")
            );

    // Ordinary pistons

    public static final RegistryObject<Block> DOUBLE_PISTON_BASE =
            register("double_piston_base", () -> new ExtendedPistonBlock(false, 2));

    public static final RegistryObject<Block> DOUBLE_STICKY_PISTON_BASE =
            register("double_sticky_piston_base", () -> new ExtendedPistonBlock(true, 2));

    public static final RegistryObject<Block> TRIPLE_PISTON_BASE =
            register("triple_piston_base", () -> new ExtendedPistonBlock(false, 3));

    public static final RegistryObject<Block> TRIPLE_STICKY_PISTON_BASE =
            register("triple_sticky_piston_base", () -> new ExtendedPistonBlock(true, 3));

    public static final RegistryObject<Block> QUADRUPLE_PISTON_BASE =
            register("quadruple_piston_base", () -> new ExtendedPistonBlock(false, 4));

    public static final RegistryObject<Block> QUADRUPLE_STICKY_PISTON_BASE =
            register("quadruple_sticky_piston_base", () -> new ExtendedPistonBlock(true, 4));

    public static final RegistryObject<Block> QUINTUPLE_PISTON_BASE =
            register("quintuple_piston_base", () -> new ExtendedPistonBlock(false, 5));

    public static final RegistryObject<Block> QUINTUPLE_STICKY_PISTON_BASE =
            register("quintuple_sticky_piston_base", () -> new ExtendedPistonBlock(true, 5));

    public static final RegistryObject<Block> SEXTUPLE_PISTON_BASE =
            register("sextuple_piston_base", () -> new ExtendedPistonBlock(false, 6));

    public static final RegistryObject<Block> SEXTUPLE_STICKY_PISTON_BASE =
            register("sextuple_sticky_piston_base", () -> new ExtendedPistonBlock(true, 6));

    public static final RegistryObject<Block> SEPTUPLE_PISTON_BASE =
            register("septuple_piston_base", () -> new ExtendedPistonBlock(false, 7));

    public static final RegistryObject<Block> SEPTUPLE_STICKY_PISTON_BASE =
            register("septuple_sticky_piston_base", () -> new ExtendedPistonBlock(true, 7));

    public static final RegistryObject<Block> OCTUPLE_PISTON_BASE =
            register("octuple_piston_base", () -> new ExtendedPistonBlock(false, 8));

    public static final RegistryObject<Block> OCTUPLE_STICKY_PISTON_BASE =
            register("octuple_sticky_piston_base", () -> new ExtendedPistonBlock(true, 8));

    // Gravitational pistons

    public static final RegistryObject<Block> GRAVITATIONAL_PISTON_BASE =
            register("gravitational_piston_base", () -> new GravitationalPiston(false));

    public static final RegistryObject<Block> GRAVITATIONAL_STICKY_PISTON_BASE =
            register("gravitational_sticky_piston_base", () -> new GravitationalPiston(true));

    // Super pistons

    public static final RegistryObject<Block> SUPER_PISTON_BASE =
            register("super_piston_base", () -> new SuperPiston(false, 1));

    public static final RegistryObject<Block> SUPER_STICKY_PISTON_BASE =
            register("super_sticky_piston_base", () -> new SuperPiston(true, 1));

    public static final RegistryObject<Block> DOUBLE_SUPER_PISTON_BASE =
            register("double_super_piston_base", () -> new SuperPiston(false, 2));

    public static final RegistryObject<Block> DOUBLE_SUPER_STICKY_PISTON_BASE =
            register("double_super_sticky_piston_base", () -> new SuperPiston(true, 2));

    public static final RegistryObject<Block> TRIPLE_SUPER_PISTON_BASE =
            register("triple_super_piston_base", () -> new SuperPiston(false, 3));

    public static final RegistryObject<Block> TRIPLE_SUPER_STICKY_PISTON_BASE =
            register("triple_super_sticky_piston_base", () -> new SuperPiston(true, 3));

    public static final RegistryObject<Block> QUADRUPLE_SUPER_PISTON_BASE =
            register("quadruple_super_piston_base", () -> new SuperPiston(false, 4));

    public static final RegistryObject<Block> QUADRUPLE_SUPER_STICKY_PISTON_BASE =
            register("quadruple_super_sticky_piston_base", () -> new SuperPiston(true, 4));

    public static final RegistryObject<Block> QUINTUPLE_SUPER_PISTON_BASE =
            register("quintuple_super_piston_base", () -> new SuperPiston(false, 5));

    public static final RegistryObject<Block> QUINTUPLE_SUPER_STICKY_PISTON_BASE =
            register("quintuple_super_sticky_piston_base", () -> new SuperPiston(true, 5));

    public static final RegistryObject<Block> SEXTUPLE_SUPER_PISTON_BASE =
            register("sextuple_super_piston_base", () -> new SuperPiston(false, 6));

    public static final RegistryObject<Block> SEXTUPLE_SUPER_STICKY_PISTON_BASE =
            register("sextuple_super_sticky_piston_base", () -> new SuperPiston(true, 6));

    public static final RegistryObject<Block> SEPTUPLE_SUPER_PISTON_BASE =
            register("septuple_super_piston_base", () -> new SuperPiston(false, 7));

    public static final RegistryObject<Block> SEPTUPLE_SUPER_STICKY_PISTON_BASE =
            register("septuple_super_sticky_piston_base", () -> new SuperPiston(true, 7));

    public static final RegistryObject<Block> OCTUPLE_SUPER_PISTON_BASE =
            register("octuple_super_piston_base", () -> new SuperPiston(false, 8));

    public static final RegistryObject<Block> OCTUPLE_SUPER_STICKY_PISTON_BASE =
            register("octuple_super_sticky_piston_base", () -> new SuperPiston(true, 8));


    // Internal moving block

    public static final RegistryObject<Block> MOVING_BLOCK =
            register(
                    "moving_block",
                    () -> new MovingBlock(
                            BlockBehaviour.Properties.of()
                                    .strength(-1.0F)
                                    .noCollission()
                                    .noOcclusion()
                    )
            );
    
 // Dimensional Anchors

    public static final RegistryObject<Block> CHUNK_LOADER =
            register(
                    "chunk_loader",
                    BlockChunkLoader::new
            );
    
    //Tank, Pump, and Quarry
    
    public static final RegistryObject<BlockTank> TANK =
            BLOCKS.register(
                    "tank",
                    BlockTank::new
            );
    
    public static final RegistryObject<Block> PUMP =
            register("pump", BlockPump::new);
    
    public static final RegistryObject<Block> QUARRY_FRAME =
            register("quarry_frame", BlockQuarryFrame::new);

    public static final RegistryObject<Block> QUARRY =
            register(
                    "quarry",
                    () -> new BlockQuarry(
                            BlockBehaviour.Properties.of()
                                    .strength(5.0F, 1200.0F),
                            "block.quarry"
                    )
            );
    
    public static final RegistryObject<Block> TUBE =
            register("tube", BlockTube::new);
    
 // Pipes

    public static final RegistryObject<Block> PIPE_HOLDER =
            register("pipe_holder", () ->
                    new BlockPipeHolder(BlockBehaviour.Properties.of())
            );
    
    // Core marker blocks

    public static final RegistryObject<Block> MARKER_VOLUME =
            register(
                    "marker_volume",
                    () -> new BlockMarkerVolume(
                            BlockBehaviour.Properties.of(),
                            "block.marker.volume"
                    )
            );

    public static final RegistryObject<Block> MARKER_PATH =
            register(
                    "marker_path",
                    () -> new BlockMarkerPath(
                            BlockBehaviour.Properties.of(),
                            "block.marker.path"
                    )
            );

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}