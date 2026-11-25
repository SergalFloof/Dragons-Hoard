
package dragonshoard.forestry.registration;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.BlockMachine;
import dragonshoard.forestry.core.machines.ItemMachine;
import dragonshoard.forestry.core.machines.TileEntityMachine;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class MachineRegistration {

	private static final Map<String, DeferredRegister<Block>> BLOCKS =
	        Map.of(
	                Constants.MOD_ID, createBlocks(Constants.MOD_ID),
	                Constants.CORE_MOD_ID, createBlocks(Constants.CORE_MOD_ID),
	                Constants.BOTANY_MOD_ID, createBlocks(Constants.BOTANY_MOD_ID),
	                Constants.GENETICS_MOD_ID, createBlocks(Constants.GENETICS_MOD_ID),
	                Constants.EXTRA_TREES_MOD_ID, createBlocks(Constants.EXTRA_TREES_MOD_ID),
	                Constants.EXTRA_BEES_MOD_ID, createBlocks(Constants.EXTRA_BEES_MOD_ID)
	        );

	private static final Map<String, DeferredRegister<Item>> ITEMS =
	        Map.of(
	                Constants.MOD_ID, createItems(Constants.MOD_ID),
	                Constants.CORE_MOD_ID, createItems(Constants.CORE_MOD_ID),
	                Constants.BOTANY_MOD_ID, createItems(Constants.BOTANY_MOD_ID),
	                Constants.GENETICS_MOD_ID, createItems(Constants.GENETICS_MOD_ID),
	                Constants.EXTRA_TREES_MOD_ID, createItems(Constants.EXTRA_TREES_MOD_ID),
	                Constants.EXTRA_BEES_MOD_ID, createItems(Constants.EXTRA_BEES_MOD_ID)
	        );

	private static final Map<String, DeferredRegister<BlockEntityType<?>>> BLOCK_ENTITIES =
	        Map.of(
	                Constants.MOD_ID, createBlockEntities(Constants.MOD_ID),
	                Constants.CORE_MOD_ID, createBlockEntities(Constants.CORE_MOD_ID),
	                Constants.BOTANY_MOD_ID, createBlockEntities(Constants.BOTANY_MOD_ID),
	                Constants.GENETICS_MOD_ID, createBlockEntities(Constants.GENETICS_MOD_ID),
	                Constants.EXTRA_TREES_MOD_ID, createBlockEntities(Constants.EXTRA_TREES_MOD_ID),
	                Constants.EXTRA_BEES_MOD_ID, createBlockEntities(Constants.EXTRA_BEES_MOD_ID)
	        );

	private static final Map<String,Map<String, RegistryObject<BlockEntityType<TileEntityMachine>>>
		> MACHINE_BLOCK_ENTITIES = new HashMap<>();

	private static DeferredRegister<Block> createBlocks(String modId) {
		return DeferredRegister.create(ForgeRegistries.BLOCKS, modId);
	}

	private static DeferredRegister<Item> createItems(String modId) {
		return DeferredRegister.create(ForgeRegistries.ITEMS, modId);
	}

	private static DeferredRegister<BlockEntityType<?>> createBlockEntities(String modId) {
		return DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, modId);
	}

	public static void register(IEventBus modEventBus) {
		BLOCKS.values().forEach(register -> register.register(modEventBus));
		ITEMS.values().forEach(register -> register.register(modEventBus));
		BLOCK_ENTITIES.values().forEach(register -> register.register(modEventBus));
	}

	public static boolean supports(String modId) {
		return BLOCKS.containsKey(modId);
	}


public static void registerMachine(
        String modId,
        String registryName,
        BlockMachine block
) {
	System.out.println("[DragonsHoard] Registering machine block: "
	        + modId + ":" + registryName);
    DeferredRegister<Block> blockRegister = BLOCKS.get(modId);
    DeferredRegister<Item> itemRegister = ITEMS.get(modId);
    DeferredRegister<BlockEntityType<?>> blockEntityRegister =
            BLOCK_ENTITIES.get(modId);

    if (blockRegister == null
            || itemRegister == null
            || blockEntityRegister == null) {
        throw new IllegalArgumentException(
                "No machine registries configured for mod ID: " + modId
        );
    }

    blockRegister.register(registryName, () -> block);

    itemRegister.register(
            registryName,
            () -> new ItemMachine(block)
    );

    AtomicReference<RegistryObject<BlockEntityType<TileEntityMachine>>> typeReference =
            new AtomicReference<>();

    RegistryObject<BlockEntityType<TileEntityMachine>> blockEntityType =
            blockEntityRegister.register(
                    registryName,
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> block.createMachineBlockEntity(
                                    typeReference.get().get(),
                                    pos,
                                    state
                            ),
                            block
                    ).build(null)
            );

    // Store the registered block entity for later lookup.
    MACHINE_BLOCK_ENTITIES
            .computeIfAbsent(modId, ignored -> new HashMap<>())
            .put(registryName, blockEntityType);

    typeReference.set(blockEntityType);
    block.setBlockEntityType(blockEntityType::get);
}


	public static RegistryObject<BlockEntityType<TileEntityMachine>> getBlockEntity(
	        String modId,
	        String registryName
	) {
	    Map<String, RegistryObject<BlockEntityType<TileEntityMachine>>> registrations =
	            MACHINE_BLOCK_ENTITIES.get(modId);

	    if (registrations == null || !registrations.containsKey(registryName)) {
	        throw new IllegalArgumentException(
	                "No machine block entity registered: "
	                        + modId + ":" + registryName
	        );
	    }

	    return registrations.get(registryName);
	}
}
