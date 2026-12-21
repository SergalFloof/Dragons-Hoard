
package com.jiraiyah.morePistons;

import com.jiraiyah.morePistons.init.ModBlockEntities;
import com.jiraiyah.morePistons.init.ModBlocks;
import com.jiraiyah.morePistons.init.ModCreativeTabs;
import com.jiraiyah.morePistons.init.ModItems;
import com.jiraiyah.morePistons.reference.Configurations;
import com.mojang.logging.LogUtils;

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