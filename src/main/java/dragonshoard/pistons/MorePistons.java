package dragonshoard.pistons;

import dragonshoard.pistons.init.ModBlockEntities;
import dragonshoard.pistons.init.ModBlocks;
import dragonshoard.pistons.init.ModCreativeTabs;
import dragonshoard.pistons.init.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;

public final class MorePistons {

    private MorePistons() {
    }

    public static void register(IEventBus modEventBus) {
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
    }
}
