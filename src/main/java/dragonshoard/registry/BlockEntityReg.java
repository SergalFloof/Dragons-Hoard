package dragonshoard.registry;

import dragonshoard.DragonsHoard;
import dragonshoard.core.tile.TileMarkerPath;
import dragonshoard.core.tile.TileMarkerVolume;
import dragonshoard.misc.chunkloader.tile.TileChunkLoader;
import dragonshoard.misc.tank.tile.TileTank;
import dragonshoard.pistons.util.MultiPistonBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class BlockEntityReg {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(
                    ForgeRegistries.BLOCK_ENTITY_TYPES,
                    DragonsHoard.MOD_ID
            );

    // Moving piston block entity

    public static final RegistryObject<BlockEntityType<MultiPistonBlockEntity>>
            PISTONS = BLOCK_ENTITIES.register(
                    "pistons",
                    () -> BlockEntityType.Builder.of(
                    		MultiPistonBlockEntity::new,
                            BlockReg.MOVING_BLOCK.get()
                    ).build(null)
            );
    
    public static final RegistryObject<BlockEntityType<TileChunkLoader>>
    CHUNK_LOADER = BLOCK_ENTITIES.register(
            "chunk_loader",
            () -> BlockEntityType.Builder.of(
                    TileChunkLoader::new,
                    BlockReg.CHUNK_LOADER.get()
            ).build(null)
    );
    
    // Tank, Pump, Quarry
    
    public static final RegistryObject<BlockEntityType<TileTank>> TANK =
            BLOCK_ENTITIES.register(
                    "tank",
                    () -> BlockEntityType.Builder.of(
                            TileTank::new,
                            BlockReg.TANK.get()
                    ).build(null)
            );
    
    // Core marker block entities

    public static final RegistryObject<BlockEntityType<TileMarkerVolume>>
            MARKER_VOLUME = BLOCK_ENTITIES.register(
                    "marker_volume",
                    () -> BlockEntityType.Builder.of(
                            TileMarkerVolume::new,
                            BlockReg.MARKER_VOLUME.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<TileMarkerPath>>
            MARKER_PATH = BLOCK_ENTITIES.register(
                    "marker_path",
                    () -> BlockEntityType.Builder.of(
                            TileMarkerPath::new,
                            BlockReg.MARKER_PATH.get()
                    ).build(null)
            );

    private BlockEntityReg() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}