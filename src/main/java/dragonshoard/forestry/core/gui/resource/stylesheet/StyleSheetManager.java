package dragonshoard.forestry.core.gui.resource.stylesheet;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.resource.textures.Texture;
import dragonshoard.forestry.core.gui.CraftGUI;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.HashMap;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
public class StyleSheetManager implements ResourceManagerReloadListener {

    public static final String DEFAULT_SHEET = "default";
    public static final String PUNNETT_SHEET = "punnett";

    private static final Map<String, StyleSheet> sheets = new HashMap<>();
    private static final Map<String, ResourceLocation> sheetLocations = new HashMap<>();

    public StyleSheetManager() {
        sheets.clear();
        sheetLocations.clear();

        CraftGUI.styleSheetManager = this;

        registerLocation(
                DEFAULT_SHEET,
                new ResourceLocation(Constants.CORE_MOD_ID, "gui/stylesheet.json")
        );

        registerLocation(
                PUNNETT_SHEET,
                new ResourceLocation(Constants.CORE_MOD_ID, "gui/punnett_stylesheet.json")
        );
    }

    @Override
    public void onResourceManagerReload(final ResourceManager manager) {
        sheets.clear();

        try {
            for (Map.Entry<String, ResourceLocation> entry : sheetLocations.entrySet()) {
                final ResourceLocation location = entry.getValue();
                final StyleSheet styleSheet = StyleSheetParser.parseSheet(manager, location);

                sheets.put(entry.getKey(), styleSheet);
            }
        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to load default stylesheet for Binnie's Mods.",
                    e
            );
        }
    }

    public static Texture getDefaultTexture(final Object key) {
        final StyleSheet styleSheet = getDefaultSheet();
        return styleSheet.getTexture(key);
    }

    public static StyleSheet getDefaultSheet() {
        return getSheet(DEFAULT_SHEET);
    }

    public static StyleSheet getSheet(final String name) {
        return sheets.get(name);
    }

    public static void registerLocation(
            final String name,
            final ResourceLocation location
    ) {
        sheetLocations.put(name, location);
    }
}