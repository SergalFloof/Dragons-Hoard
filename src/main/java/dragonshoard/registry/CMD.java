
package dragonshoard.registry;

import java.io.IOException;
import java.util.List;

import dragonshoard.config.CMDConfig;
import dragonshoard.music.cmd.FMLPlayerEventHandler;
import dragonshoard.music.cmd.ModNetwork;
import dragonshoard.music.datagen.DiscManager;
import dragonshoard.music.datagen.DiscManager.DiscDefinition;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public final class CMD {


    public static List<DiscDefinition> discDefinitions = List.of();

    private CMD() {
    }

    public static void register() {
        IEventBus modEventBus =
                FMLJavaModLoadingContext.get().getModEventBus();

        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                CMDConfig.SPEC,
                "Custom Music Discs.toml"
        );

        try {
            List<DiscDefinition> definitions =
                    DiscManager.loadDefinitions();

            discDefinitions = List.copyOf(definitions);
            ModItems.registerDiscs(definitions);
        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to load custom disc definitions.",
                    e
            );
        }

        ModItems.register(modEventBus);
        ModNetwork.register();

        MinecraftForge.EVENT_BUS.register(
                new FMLPlayerEventHandler()
        );
        
        dragonshoard.music.client.CMDClientProxy.register(modEventBus);
    }
}