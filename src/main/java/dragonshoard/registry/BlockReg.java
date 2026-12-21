package dragonshoard.registry;

import java.util.function.Supplier;

import dragonshoard.DragonsHoard;
import dragonshoard.misc.block.BlockChunkLoader;
import dragonshoard.pistons.blocks.GenericPistonBlock;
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
            register("double_piston_base",
                    () -> new GenericPistonBlock(
                            false, "double_", 2, "DoublePistonBase"));

    public static final RegistryObject<Block> DOUBLE_STICKY_PISTON_BASE =
            register("double_sticky_piston_base",
                    () -> new GenericPistonBlock(
                            true, "double_", 2, "DoubleStickyPistonBase"));

    public static final RegistryObject<Block> TRIPLE_PISTON_BASE =
            register("triple_piston_base",
                    () -> new GenericPistonBlock(
                            false, "triple_", 3, "TriplePistonBase"));

    public static final RegistryObject<Block> TRIPLE_STICKY_PISTON_BASE =
            register("triple_sticky_piston_base",
                    () -> new GenericPistonBlock(
                            true, "triple_", 3, "TripleStickyPistonBase"));

    public static final RegistryObject<Block> QUADRUPLE_PISTON_BASE =
            register("quadruple_piston_base",
                    () -> new GenericPistonBlock(
                            false, "quad_", 4, "QuadruplePistonBase"));

    public static final RegistryObject<Block> QUADRUPLE_STICKY_PISTON_BASE =
            register("quadruple_sticky_piston_base",
                    () -> new GenericPistonBlock(
                            true, "quad_", 4, "QuadrupleStickyPistonBase"));

    public static final RegistryObject<Block> QUINTUPLE_PISTON_BASE =
            register("quintuple_piston_base",
                    () -> new GenericPistonBlock(
                            false, "quint_", 5, "QuintuplePistonBase"));

    public static final RegistryObject<Block> QUINTUPLE_STICKY_PISTON_BASE =
            register("quintuple_sticky_piston_base",
                    () -> new GenericPistonBlock(
                            true, "quint_", 5, "QuintupleStickyPistonBase"));

    public static final RegistryObject<Block> SEXTUPLE_PISTON_BASE =
            register("sextuple_piston_base",
                    () -> new GenericPistonBlock(
                            false, "sext_", 6, "SextuplePistonBase"));

    public static final RegistryObject<Block> SEXTUPLE_STICKY_PISTON_BASE =
            register("sextuple_sticky_piston_base",
                    () -> new GenericPistonBlock(
                            true, "sext_", 6, "SextupleStickyPistonBase"));

    public static final RegistryObject<Block> SEPTUPLE_PISTON_BASE =
            register("septuple_piston_base",
                    () -> new GenericPistonBlock(
                            false, "sept_", 7, "SeptuplePistonBase"));

    public static final RegistryObject<Block> SEPTUPLE_STICKY_PISTON_BASE =
            register("septuple_sticky_piston_base",
                    () -> new GenericPistonBlock(
                            true, "sept_", 7, "SeptupleStickyPistonBase"));

    public static final RegistryObject<Block> OCTUPLE_PISTON_BASE =
            register("octuple_piston_base",
                    () -> new GenericPistonBlock(
                            false, "oct_", 8, "OctuplePistonBase"));

    public static final RegistryObject<Block> OCTUPLE_STICKY_PISTON_BASE =
            register("octuple_sticky_piston_base",
                    () -> new GenericPistonBlock(
                            true, "oct_", 8, "OctupleStickyPistonBase"));

    // Gravitational pistons

    public static final RegistryObject<Block> GRAVITATIONAL_PISTON_BASE =
            register(
                    "gravitational_piston_base",
                    () -> new GravitationalPiston(
                            false, "GravitationalPistonBase")
            );

    public static final RegistryObject<Block> GRAVITATIONAL_STICKY_PISTON_BASE =
            register(
                    "gravitational_sticky_piston_base",
                    () -> new GravitationalPiston(
                            true, "GravitationalStickyPistonBase")
            );

    // Super pistons

    public static final RegistryObject<Block> SUPER_PISTON_BASE =
            register("super_piston_base",
                    () -> new SuperPiston(
                            false, "", 1, "SuperPistonBase"));

    public static final RegistryObject<Block> SUPER_STICKY_PISTON_BASE =
            register("super_sticky_piston_base",
                    () -> new SuperPiston(
                            true, "", 1, "SuperStickyPistonBase"));

    public static final RegistryObject<Block> DOUBLE_SUPER_PISTON_BASE =
            register("double_super_piston_base",
                    () -> new SuperPiston(
                            false, "double_", 2, "DoubleSuperPistonBase"));

    public static final RegistryObject<Block> DOUBLE_SUPER_STICKY_PISTON_BASE =
            register("double_super_sticky_piston_base",
                    () -> new SuperPiston(
                            true, "double_", 2, "DoubleSuperStickyPistonBase"));

    public static final RegistryObject<Block> TRIPLE_SUPER_PISTON_BASE =
            register("triple_super_piston_base",
                    () -> new SuperPiston(
                            false, "triple_", 3, "TripleSuperPistonBase"));

    public static final RegistryObject<Block> TRIPLE_SUPER_STICKY_PISTON_BASE =
            register("triple_super_sticky_piston_base",
                    () -> new SuperPiston(
                            true, "triple_", 3, "TripleSuperStickyPistonBase"));

    public static final RegistryObject<Block> QUADRUPLE_SUPER_PISTON_BASE =
            register("quadruple_super_piston_base",
                    () -> new SuperPiston(
                            false, "quad_", 4, "QuadrupleSuperPistonBase"));

    public static final RegistryObject<Block> QUADRUPLE_SUPER_STICKY_PISTON_BASE =
            register("quadruple_super_sticky_piston_base",
                    () -> new SuperPiston(
                            true, "quad_", 4, "QuadrupleSuperStickyPistonBase"));

    public static final RegistryObject<Block> QUINTUPLE_SUPER_PISTON_BASE =
            register("quintuple_super_piston_base",
                    () -> new SuperPiston(
                            false, "quint_", 5, "QuintupleSuperPistonBase"));

    public static final RegistryObject<Block> QUINTUPLE_SUPER_STICKY_PISTON_BASE =
            register("quintuple_super_sticky_piston_base",
                    () -> new SuperPiston(
                            true, "quint_", 5, "QuintupleSuperStickyPistonBase"));

    public static final RegistryObject<Block> SEXTUPLE_SUPER_PISTON_BASE =
            register("sextuple_super_piston_base",
                    () -> new SuperPiston(
                            false, "sext_", 6, "SextupleSuperPistonBase"));

    public static final RegistryObject<Block> SEXTUPLE_SUPER_STICKY_PISTON_BASE =
            register("sextuple_super_sticky_piston_base",
                    () -> new SuperPiston(
                            true, "sext_", 6, "SextupleSuperStickyPistonBase"));

    public static final RegistryObject<Block> SEPTUPLE_SUPER_PISTON_BASE =
            register("septuple_super_piston_base",
                    () -> new SuperPiston(
                            false, "sept_", 7, "SeptupleSuperPistonBase"));

    public static final RegistryObject<Block> SEPTUPLE_SUPER_STICKY_PISTON_BASE =
            register("septuple_super_sticky_piston_base",
                    () -> new SuperPiston(
                            true, "sept_", 7, "SeptupleSuperStickyPistonBase"));

    public static final RegistryObject<Block> OCTUPLE_SUPER_PISTON_BASE =
            register("octuple_super_piston_base",
                    () -> new SuperPiston(
                            false, "oct_", 8, "OctupleSuperPistonBase"));

    public static final RegistryObject<Block> OCTUPLE_SUPER_STICKY_PISTON_BASE =
            register("octuple_super_sticky_piston_base",
                    () -> new SuperPiston(
                            true, "oct_", 8, "OctupleSuperStickyPistonBase"));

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

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}