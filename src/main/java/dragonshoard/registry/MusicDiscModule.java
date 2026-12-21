package dragonshoard.registry;

import dragonshoard.config.MusicDiscConfig;
import dragonshoard.music.DiscCatalog;
import dragonshoard.music.DiscCatalog.DiscEntry;
import dragonshoard.music.DiscJarPackBuilder;
import dragonshoard.music.MusicDiscEvents;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.io.IOException;
import java.util.List;

public final class MusicDiscModule {

    public static List<DiscEntry> entries = List.of();

    private MusicDiscModule() {}

    public static void register() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                MusicDiscConfig.SPEC,
                "dragons_hoard-music_discs.toml"
        );

        try {
            entries = List.copyOf(DiscCatalog.scanAll());
            ItemReg.registerDiscs(entries);
            DiscJarPackBuilder.init(modEventBus, entries);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to initialize Dragon's Hoard custom music discs.", ex);
        }

        ItemReg.register(modEventBus);
        MinecraftForge.EVENT_BUS.register(new MusicDiscEvents());
    }
}
