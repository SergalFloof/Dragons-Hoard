package dragonshoard.api.core;

import java.util.HashMap;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModContainer;

public final class BuildCraftAPI {

    public static IFakePlayerProvider fakePlayerProvider;

    public static final Set<Block> softBlocks = new java.util.HashSet<>();

    public static final HashMap<String, IWorldProperty> worldProperties = new HashMap<>();

    public static String getVersion() {
        return ModList.get()
                .getModContainerById("buildcraftlib")
                .map(container -> container.getModInfo().getVersion().toString())
                .orElse("UNKNOWN VERSION");
    }

    public static IWorldProperty getWorldProperty(String name) {
        return worldProperties.get(name);
    }

    public static void registerWorldProperty(String name, IWorldProperty property) {
        if (worldProperties.containsKey(name)) {
            BCLog.logger.warn(
                    "The WorldProperty key '{}' is being overridden with {}!",
                    name,
                    property.getClass().getSimpleName()
            );
        }

        worldProperties.put(name, property);
    }

    public static boolean isSoftBlock(Level level, BlockPos pos) {
        IWorldProperty property = worldProperties.get("soft");
        return property != null && property.get(level, pos);
    }

    public static ResourceLocation nameToResourceLocation(String name) {
        if (name.indexOf(':') > 0) {
            return new ResourceLocation(name);
        }

        ModContainer modContainer = ModLoadingContext.get().getActiveContainer();

        if (modContainer == null) {
            throw new IllegalStateException(
                    "Illegal recipe name " + name
                            + ". Provide domain id to register it correctly."
            );
        }

        return new ResourceLocation(modContainer.getModId(), name);
    }
}