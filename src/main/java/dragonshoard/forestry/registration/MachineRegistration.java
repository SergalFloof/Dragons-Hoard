
package dragonshoard.forestry.registration;

import java.util.Map;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.BlockMachine;
import dragonshoard.forestry.core.machines.ItemMachine;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class MachineRegistration {

    private static final Map<String, DeferredRegister<Block>> BLOCKS =
            Map.of(
                    Constants.MOD_ID,
                    createBlocks(Constants.MOD_ID),
                    Constants.CORE_MOD_ID,
                    createBlocks(Constants.CORE_MOD_ID),
                    Constants.BOTANY_MOD_ID,
                    createBlocks(Constants.BOTANY_MOD_ID),
                    Constants.GENETICS_MOD_ID,
                    createBlocks(Constants.GENETICS_MOD_ID)
            );

    private static final Map<String, DeferredRegister<Item>> ITEMS =
            Map.of(
                    Constants.MOD_ID,
                    createItems(Constants.MOD_ID),
                    Constants.CORE_MOD_ID,
                    createItems(Constants.CORE_MOD_ID),
                    Constants.BOTANY_MOD_ID,
                    createItems(Constants.BOTANY_MOD_ID),
                    Constants.GENETICS_MOD_ID,
                    createItems(Constants.GENETICS_MOD_ID)
            );

    private static DeferredRegister<Block> createBlocks(String modId) {
        return DeferredRegister.create(ForgeRegistries.BLOCKS, modId);
    }

    private static DeferredRegister<Item> createItems(String modId) {
        return DeferredRegister.create(ForgeRegistries.ITEMS, modId);
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.values().forEach(register -> register.register(modEventBus));
        ITEMS.values().forEach(register -> register.register(modEventBus));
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

        if (blockRegister == null || itemRegister == null) {
            throw new IllegalArgumentException(
                    "No machine registries configured for mod ID: " + modId
            );
        }

        blockRegister.register(registryName, () -> block);
        itemRegister.register(
                registryName,
                () -> new ItemMachine(block)
        );
    }

    private MachineRegistration() {
    }
}
