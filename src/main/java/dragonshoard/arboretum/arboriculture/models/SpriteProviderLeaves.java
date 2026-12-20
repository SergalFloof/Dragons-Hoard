package dragonshoard.arboretum.arboriculture.models;

import java.awt.Color;

import dragonshoard.arboretum.api.arboriculture.EnumLeafType;
import dragonshoard.arboretum.api.arboriculture.ILeafSpriteProvider;
import net.minecraft.resources.ResourceLocation;

public class SpriteProviderLeaves implements ILeafSpriteProvider {

    private final TextureLeaves leafTexture;
    private final int color;
    private final int colorPollinated;

    public SpriteProviderLeaves(EnumLeafType leafType, Color color, Color colorPollinated) {
        this.leafTexture = TextureLeaves.get(leafType);
        this.color = color.getRGB();
        this.colorPollinated = colorPollinated.getRGB();
    }

    @Override
    public int getColor(boolean pollinated) {
        return pollinated ? colorPollinated : color;
    }

    @Override
    public ResourceLocation getSprite(boolean pollinated, boolean fancy) {
        return leafTexture.getSprite(pollinated, fancy);
    }
}
