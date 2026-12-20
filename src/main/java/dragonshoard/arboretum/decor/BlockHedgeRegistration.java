package dragonshoard.arboretum.decor;

import dragonshoard.arboretum.core.config.Constants;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class BlockHedgeRegistration {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(
                    ForgeRegistries.BLOCKS,
                    Constants.ASSETS
            );

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(
                    ForgeRegistries.ITEMS,
                    Constants.ASSETS
            );

    public static final RegistryObject<BlockHedge> HEDGE =
            BLOCKS.register("hedge", BlockHedge::new);

    public static final RegistryObject<Item> HEDGE_ITEM =
            ITEMS.register(
                    "hedge",
                    () -> new ItemHedge(
                            HEDGE.get(),
                            new Item.Properties()
                    )
            );

    private BlockHedgeRegistration() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }
}