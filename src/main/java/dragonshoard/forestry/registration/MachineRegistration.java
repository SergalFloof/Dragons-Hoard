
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
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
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
	
	private static final Map<String, Map<String, BlockMachine>>
    MACHINE_BLOCKS = new HashMap<>();
	
	private static final Map<String, Map<String, RegistryObject<Block>>>
    MACHINE_BLOCK_REGISTRY_OBJECTS = new HashMap<>();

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

	    modEventBus.addListener(
	            EventPriority.LOWEST,
	            MachineRegistration::onRegister
	    );
	}

	public static boolean supports(String modId) {
		return BLOCKS.containsKey(modId);
	}


public static void registerMachine(
        String modId,
        String registryName,
        BlockMachine block
) {
	MachineRegistrationDebug.log(
	        "Queueing machine block: " + modId + ":" + registryName
	);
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

    RegistryObject<Block> blockRegistryObject =
            blockRegister.register(registryName, () -> {
                MachineRegistrationDebug.log(
                        "Forge processing block supplier: "
                                + modId + ":" + registryName
                );
                return block;
            });

    MACHINE_BLOCK_REGISTRY_OBJECTS
            .computeIfAbsent(modId, ignored -> new HashMap<>())
            .put(registryName, blockRegistryObject);
    itemRegister.register(
            registryName,
            () -> new ItemMachine(block)
            
            
    );
    
    MACHINE_BLOCKS
    .computeIfAbsent(modId, ignored -> new HashMap<>())
    .put(registryName, block);

MachineRegistrationDebug.log(
    "Tracking machine block: " + modId + ":" + registryName
            + " | Total tracked for mod: "
            + MACHINE_BLOCKS.get(modId).size()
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
	
	private static void onRegister(RegisterEvent event) {
	    if (!ForgeRegistries.Keys.BLOCKS.equals(event.getRegistryKey())) {
	        return;
	    }

	    MachineRegistrationDebug.log(
	            "===== BLOCK REGISTRY EVENT: CHECKING MACHINE BLOCKS ====="
	    );

	    MACHINE_BLOCKS.forEach((modId, blocks) -> {
	        blocks.forEach((registryName, block) -> {
	            RegistryObject<Block> registryObject =
	                    MACHINE_BLOCK_REGISTRY_OBJECTS
	                            .getOrDefault(modId, Map.of())
	                            .get(registryName);

	            boolean registered =
	                    registryObject != null && registryObject.isPresent();

	            String holderKey = block.builtInRegistryHolder()
	                    .unwrapKey()
	                    .map(key -> key.location().toString())
	                    .orElse("<UNBOUND>");

	            MachineRegistrationDebug.log(
	                    "Machine block " + modId + ":" + registryName
	                            + " | RegistryObject present: " + registered
	                            + " | Holder key: " + holderKey
	            );
	        });
	    });

	    MachineRegistrationDebug.log(
	            "===== END MACHINE BLOCK REGISTRY CHECK ====="
	    );
	}
}
