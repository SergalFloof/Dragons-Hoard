
package dragonshoard.forestry.registration;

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
                    Constants.GENETICS_MOD_ID, createBlocks(Constants.GENETICS_MOD_ID)
            );

    private static final Map<String, DeferredRegister<Item>> ITEMS =
            Map.of(
                    Constants.MOD_ID, createItems(Constants.MOD_ID),
                    Constants.CORE_MOD_ID, createItems(Constants.CORE_MOD_ID),
                    Constants.BOTANY_MOD_ID, createItems(Constants.BOTANY_MOD_ID),
                    Constants.GENETICS_MOD_ID, createItems(Constants.GENETICS_MOD_ID)
            );

    private static final Map<String, DeferredRegister<BlockEntityType<?>>> BLOCK_ENTITIES =
            Map.of(
                    Constants.MOD_ID, createBlockEntities(Constants.MOD_ID),
                    Constants.CORE_MOD_ID, createBlockEntities(Constants.CORE_MOD_ID),
                    Constants.BOTANY_MOD_ID, createBlockEntities(Constants.BOTANY_MOD_ID),
                    Constants.GENETICS_MOD_ID, createBlockEntities(Constants.GENETICS_MOD_ID)
            );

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

        typeReference.set(blockEntityType);
        block.setBlockEntityType(blockEntityType::get);
    }

    public static RegistryObject<BlockEntityType<TileEntityMachine>> getBlockEntity(
            String modId,
            String registryName
    ) {
        DeferredRegister<BlockEntityType<?>> register =
                BLOCK_ENTITIES.get(modId);

        if (register == null) {
            throw new IllegalArgumentException(
                    "No machine block entity registry configured for mod ID: " + modId
            );
        }

        return register.getEntries()
                .stream()
                .filter(entry -> entry.getId().getPath().equals(registryName))
                .map(entry -> {
                    @SuppressWarnings("unchecked")
                    RegistryObject<BlockEntityType<TileEntityMachine>> result =
                            (RegistryObject<BlockEntityType<TileEntityMachine>>) (RegistryObject<?>) entry;
                    return result;
                })
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No machine block entity registered: "
                                + modId + ":" + registryName
                ));
    }

    private MachineRegistration() {
    }
}
