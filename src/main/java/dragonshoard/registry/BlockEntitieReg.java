package dragonshoard.registry;

import dragonshoard.DragonsHoard;
import dragonshoard.pistons.tileEntities.TileEntityMorePistons;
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

    public static final RegistryObject<BlockEntityType<TileEntityMorePistons>>
            MORE_PISTONS = BLOCK_ENTITIES.register(
                    "more_pistons",
                    () -> BlockEntityType.Builder.of(
                            TileEntityMorePistons::new,
                            BlockReg.MOVING_BLOCK.get()
                    ).build(null)
            );

    private BlockEntitieReg() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}