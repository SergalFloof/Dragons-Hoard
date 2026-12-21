package dragonshoard.registry;

import dragonshoard.DragonsHoard;
import dragonshoard.misc.tile.TileChunkLoader;
import dragonshoard.pistons.tileEntities.TileEntityPiston;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class BlockEntitieReg {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(
                    ForgeRegistries.BLOCK_ENTITY_TYPES,
                    DragonsHoard.MOD_ID
            );

    // Moving piston block entity

    public static final RegistryObject<BlockEntityType<TileEntityPiston>>
            PISTONS = BLOCK_ENTITIES.register(
                    "pistons",
                    () -> BlockEntityType.Builder.of(
                            TileEntityPiston::new,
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

    private BlockEntitieReg() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}