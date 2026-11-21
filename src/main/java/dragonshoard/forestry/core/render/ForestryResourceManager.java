
package dragonshoard.forestry.core.render;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.forestry.core.AbstractMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ForestryResourceManager {

    private static final ForestryResourceManager INSTANCE =
            new ForestryResourceManager();

    private final List<ForestrySprite> sprites = new ArrayList<>();

    private ForestryResourceManager() {
    }

    public static ForestryResourceManager getInstance() {
        return INSTANCE;
    }

    // ---------------------------------------------------------------------
    // Resource creation
    // ---------------------------------------------------------------------

    public ForestryResource getPNG(
            AbstractMod mod,
            ResourceType type,
            String path
    ) {
        return getPNG(mod.getModId(), type, path);
    }

    public ForestryResource getPNG(
            String modId,
            ResourceType type,
            String path
    ) {
        return getFile(modId, type, path + ".png");
    }

    public ForestryResource getFile(
            AbstractMod mod,
            ResourceType type,
            String path
    ) {
        return getFile(mod.getModId(), type, path);
    }

    public ForestryResource getFile(
            String modId,
            ResourceType type,
            String path
    ) {
        return new ForestryResource(modId, type, path);
    }

    // ---------------------------------------------------------------------
    // Sprite registration
    // ---------------------------------------------------------------------

    public void registerSprite(ForestrySprite sprite) {
        if (!sprites.contains(sprite)) {
            sprites.add(sprite);
        }
    }

    public ForestrySprite getItemSprite(
            AbstractMod mod,
            String path
    ) {
        return getItemSprite(mod.getModId(), path);
    }

    public ForestrySprite getItemSprite(
            String modId,
            String path
    ) {
        return new ForestrySprite(modId, ResourceType.ITEM, path);
    }

    public ForestrySprite getBlockSprite(
            AbstractMod mod,
            String path
    ) {
        return getBlockSprite(mod.getModId(), path);
    }

    public ForestrySprite getBlockSprite(
            String modId,
            String path
    ) {
        return new ForestrySprite(modId, ResourceType.Block, path);
    }

    // ---------------------------------------------------------------------
    // Special genetics sprites
    // ---------------------------------------------------------------------

    // TODO: Move these assets to Binnie Core.
    public ForestrySprite getUndiscoveredBeeSprite() {
        return new ForestrySprite(
                "extrabees",
                ResourceType.ITEM,
                "icon/undiscovered_bee"
        );
    }

    // TODO: Move these assets to Binnie Core.
    public ForestrySprite getDiscoveredBeeSprite() {
        return new ForestrySprite(
                "extrabees",
                ResourceType.ITEM,
                "icon/discovered_bee"
        );
    }

    // ---------------------------------------------------------------------
    // Client sprite registration
    // ---------------------------------------------------------------------

    @OnlyIn(Dist.CLIENT)
    public void registerSprites() {
        for (ForestrySprite sprite : sprites) {
            TextureManagerForestry.getInstance()
                    .registerSpriteResource(sprite);
        }
    }
}
