package dragonshoard.forestry.core.render;

import java.util.ArrayList;
import java.util.List;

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

    public ForestryResource getPNG(
            String modId,
            ResourceType type,
            String path
    ) {
        return getFile(modId, type, path + ".png");
    }

    public ForestryResource getFile(
            String modId,
            ResourceType type,
            String path
    ) {
        return new ForestryResource(modId, type, path);
    }

    public void registerSprite(ForestrySprite sprite) {
        if (!sprites.contains(sprite)) {
            sprites.add(sprite);
        }
    }

    public ForestrySprite getItemSprite(String modId, String path) {
        return new ForestrySprite(modId, ResourceType.ITEM, path);
    }

    public ForestrySprite getBlockSprite(String modId, String path) {
        return new ForestrySprite(modId, ResourceType.Block, path);
    }

    @OnlyIn(Dist.CLIENT)
    public void registerSprites() {
        for (ForestrySprite sprite : sprites) {
            // Sprite registration is handled by TextureManagerForestry.
            TextureManagerForestry.getInstance()
                    .registerSpriteResource(sprite);
        }
    }
}