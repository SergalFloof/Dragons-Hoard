package dragonshoard.binnie.botany.ceramic;

import dragonshoard.binnie.botany.Botany;
import dragonshoard.binnie.botany.api.genetics.EnumFlowerColor;
import dragonshoard.binnie.botany.items.CeramicItems;
import dragonshoard.binnie.botany.registration.BotanyBlockRegistration;
import dragonshoard.binnie.design.EnumPattern;
import dragonshoard.binnie.design.api.DesignAPI;
import dragonshoard.binnie.design.api.IDesignMaterial;
import dragonshoard.binnie.design.api.IDesignSystem;
import dragonshoard.binnie.design.api.IPattern;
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

public class CeramicDesignSystem implements IDesignSystem {

    public static final CeramicDesignSystem instance = new CeramicDesignSystem();

    private final Map<Integer, TextureAtlasSprite> primary;
    private final Map<Integer, TextureAtlasSprite> secondary;

    CeramicDesignSystem() {
        primary = new HashMap<>();
        secondary = new HashMap<>();
        DesignAPI.manager.registerDesignSystem(this);
    }

    @Override
    public IDesignMaterial getDefaultMaterial() {
        return CeramicColor.get(EnumFlowerColor.White);
    }

    @Override
    public IDesignMaterial getDefaultMaterial2() {
        return CeramicColor.get(EnumFlowerColor.Black);
    }

    @Override
    public IDesignMaterial getMaterial(int id) {
        return CeramicColor.get(EnumFlowerColor.get(id));
    }

    @Override
    public int getMaterialIndex(IDesignMaterial material) {
        return ((CeramicColor) material).getMaterialIndex();
    }

    public String getTexturePath() {
        return "blocks/ceramic";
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
        var textureAtlas = Minecraft.getInstance()
                .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);

        for (EnumPattern pattern : EnumPattern.values()) {
            String patternName = pattern.toString().toLowerCase();

            ResourceLocation primaryLocation = new ResourceLocation(
                    getModId(),
                    getTexturePath() + "/" + patternName + ".0"
            );

            ResourceLocation secondaryLocation = new ResourceLocation(
                    getModId(),
                    getTexturePath() + "/" + patternName + ".1"
            );

            primary.put(pattern.getIndex(), textureAtlas.apply(primaryLocation));
            secondary.put(pattern.getIndex(), textureAtlas.apply(secondaryLocation));
        }
    }

    public String getModId() {
        return Botany.instance.getModId();
    }

    @Override
    public ItemStack getAdhesive() {
        return CeramicItems.MORTAR.get(1);
    }

    @Override
    @Nullable
    public IDesignMaterial getMaterial(ItemStack itemStack) {
        if (itemStack.is(BotanyBlockRegistration.CERAMIC.get().asItem())) {
            if (itemStack.hasTag()) {
                return getMaterial(itemStack.getTag().getInt("Color"));
            }

            return getDefaultMaterial();
        }

        return null;
    }
}