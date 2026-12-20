
package dragonshoard.arboretum.arboriculture.models;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import dragonshoard.arboretum.api.arboriculture.EnumLeafType;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.render.TextureManagerForestry;
import net.minecraft.resources.ResourceLocation;

public class TextureLeaves {

    private static final Map<EnumLeafType, TextureLeaves> LEAF_TEXTURES =
        new EnumMap<>(EnumLeafType.class);

    static {
        for (EnumLeafType leafType : EnumLeafType.values()) {
            LEAF_TEXTURES.put(leafType, new TextureLeaves(leafType));
        }
    }

    /**
     * Register all dynamically selected leaf sprites before the block atlas
     * is stitched. These textures are not referenced by static model JSON.
     */
    public static void registerSprites() {
        for (TextureLeaves textures : LEAF_TEXTURES.values()) {
            TextureManagerForestry.registerSprite(textures.plain);
            TextureManagerForestry.registerSprite(textures.fancy);
            TextureManagerForestry.registerSprite(textures.pollinatedPlain);
            TextureManagerForestry.registerSprite(textures.pollinatedFancy);
        }
    }

    public static TextureLeaves get(EnumLeafType leafType) {
        return LEAF_TEXTURES.get(leafType);
    }

    private final ResourceLocation plain;
    private final ResourceLocation fancy;
    private final ResourceLocation pollinatedPlain;
    private final ResourceLocation pollinatedFancy;

    private TextureLeaves(EnumLeafType leafType) {
        String ident = leafType.toString().toLowerCase(Locale.ENGLISH);

        this.plain = new ResourceLocation(
            Constants.ASSETS, "block/leaves/" + ident + ".plain"
        );
        this.fancy = new ResourceLocation(
            Constants.ASSETS, "block/leaves/" + ident + ".fancy"
        );
        this.pollinatedPlain = new ResourceLocation(
            Constants.ASSETS, "block/leaves/" + ident + ".changed.plain"
        );
        this.pollinatedFancy = new ResourceLocation(
            Constants.ASSETS, "block/leaves/" + ident + ".changed"
        );
    }

    public ResourceLocation getSprite(boolean pollinated, boolean fancy) {
        if (pollinated) {
            return fancy ? pollinatedFancy : pollinatedPlain;
        }

        return fancy ? this.fancy : this.plain;
    }
}
