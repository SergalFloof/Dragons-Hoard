package dragonshoard.forestry.botany.models;

import dragonshoard.forestry.core.render.ForestrySprite;
import dragonshoard.forestry.api.botany.genetics.IFlowerType;
import dragonshoard.forestry.botany.Botany;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.render.ForestryResourceManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public class FlowerSpriteManager {

    private static final Map<IFlowerType, FlowerSprites> flowerSprites =
            new HashMap<>();

    public static void initSprites(IFlowerType type) {
        if (flowerSprites.containsKey(type)) {
            return;
        }

        flowerSprites.put(type, new FlowerSprites(type));
    }

    @Nullable
    @OnlyIn(Dist.CLIENT)
    public static TextureAtlasSprite getStem(
            IFlowerType type,
            int section,
            boolean flowered
    ) {
        FlowerSprites flower = flowerSprites.get(type);

        if (flower == null) {
            return null;
        }

        return flower.getStem(type, section, flowered);
    }

    @Nullable
    @OnlyIn(Dist.CLIENT)
    public static TextureAtlasSprite getPetal(
            IFlowerType type,
            int section,
            boolean flowered
    ) {
        FlowerSprites flower = flowerSprites.get(type);

        if (flower == null) {
            return null;
        }

        return flower.getPetal(type, section, flowered);
    }

    @Nullable
    @OnlyIn(Dist.CLIENT)
    public static TextureAtlasSprite getVariant(
            IFlowerType type,
            int section,
            boolean flowered
    ) {
        FlowerSprites flower = flowerSprites.get(type);

        if (flower == null) {
            return null;
        }

        return flower.getVariant(type, section, flowered);
    }

    private static class FlowerSprites {

        private final ForestrySprite[] stem;
        private final ForestrySprite[] variant;
        private final ForestrySprite[] petal;
        private final ForestrySprite[] unflowered;
        private final int sections;

        public FlowerSprites(IFlowerType type) {
            sections = type.getSections();

            stem = new ForestrySprite[sections];
            petal = new ForestrySprite[sections];
            variant = new ForestrySprite[sections];
            unflowered = new ForestrySprite[sections];

            for (int section = 0; section < sections; ++section) {
                String suffix = section == 0
                        ? ""
                        : String.valueOf(section + 1);

                String prefix = sections == 1
                        ? ""
                        : "double/";

                String flowerName = type.toString().toLowerCase();

                stem[section] = ForestryResourceManager.getInstance().getBlockSprite(
                		Constants.BOTANY_MOD_ID,
                        "flowers/" + prefix + flowerName + suffix + ".0"
                );

                petal[section] = ForestryResourceManager.getInstance().getBlockSprite(
                		Constants.BOTANY_MOD_ID,
                        "flowers/" + prefix + flowerName + suffix + ".1"
                );

                variant[section] = ForestryResourceManager.getInstance().getBlockSprite(
                		Constants.BOTANY_MOD_ID,
                        "flowers/" + prefix + flowerName + suffix + ".2"
                );

                unflowered[section] = ForestryResourceManager.getInstance().getBlockSprite(
                		Constants.BOTANY_MOD_ID,
                        "flowers/" + prefix + flowerName + suffix + ".3"
                );
            }
        }

        @OnlyIn(Dist.CLIENT)
        public TextureAtlasSprite getStem(
                IFlowerType type,
                int section,
                boolean flowered
        ) {
            return stem[section % sections].getSprite();
        }

        @OnlyIn(Dist.CLIENT)
        public TextureAtlasSprite getPetal(
                IFlowerType type,
                int section,
                boolean flowered
        ) {
            return (flowered
                    ? petal[section % sections]
                    : unflowered[section % sections]
            ).getSprite();
        }

        @Nullable
        @OnlyIn(Dist.CLIENT)
        public TextureAtlasSprite getVariant(
                IFlowerType type,
                int section,
                boolean flowered
        ) {
            return flowered
                    ? variant[section % sections].getSprite()
                    : null;
        }
    }
}