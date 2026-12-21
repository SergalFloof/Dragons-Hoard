
package dragonshoard.pistons;

import com.mojang.logging.LogUtils;

import dragonshoard.pistons.init.ModBlockEntities;
import dragonshoard.pistons.init.ModBlocks;
import dragonshoard.pistons.init.ModCreativeTabs;
import dragonshoard.pistons.init.ModItems;
import dragonshoard.pistons.reference.Configurations;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import org.slf4j.Logger;

@Mod(MorePistons.MOD_ID)
public class MorePistons {

    public static final String MOD_ID = "morepistons";
    public static final String MOD_NAME = "More Pistons";

    public static final Logger LOGGER = LogUtils.getLogger();

    public MorePistons() {
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                Configurations.SPEC
        );

        LOGGER.info("{} is initializing", MOD_NAME);
        
        IEventBus modEventBus =
                FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
    }
}