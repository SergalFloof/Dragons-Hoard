
package dragonshoard.binnie.extratrees.carpentry;

import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.items.ExtraTreeItems;
import dragonshoard.binnie.extratrees.wood.planks.ExtraTreePlanks;
import dragonshoard.forestry.api.arboriculture.CarpentryManager;
import dragonshoard.forestry.api.design.DesignAPI;
import dragonshoard.forestry.api.design.IDesignMaterial;
import dragonshoard.forestry.api.design.IDesignSystem;
import dragonshoard.forestry.api.design.IPattern;
import dragonshoard.forestry.design.EnumPattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public enum DesignSystem implements IDesignSystem {
    Wood,
    Glass;

    private final Map<Integer, TextureAtlasSprite> primary;
    private final Map<Integer, TextureAtlasSprite> secondary;

    DesignSystem() {
        this.primary = new HashMap<>();
        this.secondary = new HashMap<>();
        DesignAPI.manager.registerDesignSystem(this);
    }

    @Override
    public IDesignMaterial getDefaultMaterial() {
        return switch (this) {
            case Glass -> GlassType.get(0);
            case Wood -> ExtraTreePlanks.Fir;
        };
    }

    @Override
    public IDesignMaterial getDefaultMaterial2() {
        return switch (this) {
            case Glass -> GlassType.get(1);
            case Wood -> ExtraTreePlanks.Whitebeam;
        };
    }

    @Override
    @Nullable
    public IDesignMaterial getMaterial(int id) {
        return switch (this) {
            case Glass -> GlassType.get(id);
            case Wood -> CarpentryManager.carpentryInterface.getWoodMaterial(id);
        };
    }

    @Override
    public int getMaterialIndex(IDesignMaterial material) {
        return switch (this) {
            case Glass -> GlassType.getIndex(material);
            case Wood -> CarpentryManager.carpentryInterface.getCarpentryWoodIndex(material);
        };
    }

    public String getTexturePath() {
        return switch (this) {
            case Glass -> "glass";
            case Wood -> "patterns";
        };
    }

    @Override
    @Nullable
    public IDesignMaterial getMaterial(ItemStack stack) {
        return switch (this) {
            case Glass -> GlassType.get(stack);
            case Wood -> CarpentryManager.carpentryInterface.getWoodMaterial(stack);
        };
    }

    @Override
    public ItemStack getAdhesive() {
        return switch (this) {
            case Glass -> ExtraTreeItems.GLASS_FITTING.get(1);
            case Wood -> ExtraTreeItems.WOOD_WAX.get(1);
        };
    }

    @Override
    @Nullable
    @OnlyIn(Dist.CLIENT)
    public TextureAtlasSprite getPrimarySprite(IPattern pattern) {
        return primary.get(pattern.getIndex());
    }

    @Override
    @Nullable
    @OnlyIn(Dist.CLIENT)
    public TextureAtlasSprite getSecondarySprite(IPattern pattern) {
        return secondary.get(pattern.getIndex());
    }


@Override
@OnlyIn(Dist.CLIENT)
public void registerSprites() {
    Function<ResourceLocation, TextureAtlasSprite> textureAtlas =
            Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);

    for (EnumPattern pattern : EnumPattern.values()) {
        ResourceLocation primaryLocation = new ResourceLocation(
                getModId(),
                "blocks/" + getTexturePath() + '/'
                        + pattern.toString().toLowerCase() + ".0"
        );

        ResourceLocation secondaryLocation = new ResourceLocation(
                getModId(),
                "blocks/" + getTexturePath() + '/'
                        + pattern.toString().toLowerCase() + ".1"
        );

        this.primary.put(
                pattern.ordinal(),
                textureAtlas.apply(primaryLocation)
        );

        this.secondary.put(
                pattern.ordinal(),
                textureAtlas.apply(secondaryLocation)
        );
    }
}


    public String getModId() {
        return ExtraTrees.instance.getModId();
    }
}
