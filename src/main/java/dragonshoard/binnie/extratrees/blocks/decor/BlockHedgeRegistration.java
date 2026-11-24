
package dragonshoard.binnie.extratrees.blocks.decor;

import dragonshoard.forestry.core.config.Constants;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class BlockHedgeRegistration {

    public static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS =
            DeferredRegister.create(
                    ForgeRegistries.BLOCKS,
                    Constants.EXTRA_TREES_MOD_ID
            );

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(
                    ForgeRegistries.ITEMS,
                    Constants.EXTRA_TREES_MOD_ID
            );

    private static final BlockHedge HEDGE_BLOCK = new BlockHedge();

    public static final RegistryObject<BlockHedge> HEDGE =
            BLOCKS.register(
                    "hedge",
                    () -> HEDGE_BLOCK
            );

    public static final RegistryObject<Item> HEDGE_ITEM =
            ITEMS.register(
                    "hedge",
                    () -> new ItemHedge(HEDGE_BLOCK, new Item.Properties())
            );

    private BlockHedgeRegistration() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }
}
