package dragonshoard.pistons;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import dragonshoard.pistons.init.ModBlockEntities;
import dragonshoard.pistons.init.ModBlocks;
import dragonshoard.pistons.init.ModCreativeTabs;
import dragonshoard.pistons.init.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;

public final class MorePistons {

    public static final Logger LOGGER = LogUtils.getLogger();

    private MorePistons() {
    }

    public static void register(IEventBus modEventBus) {
        LOGGER.info("Registering More Pistons as part of Dragons-Hoard");

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
    }
}
