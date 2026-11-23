
package dragonshoard.binnie.extratrees.wood.planks;

import dragonshoard.forestry.api.arboriculture.EnumVanillaWoodType;
import dragonshoard.forestry.api.arboriculture.IWoodType;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public enum VanillaPlanks implements IPlankType {
    OAK(11833434, EnumVanillaWoodType.OAK),
    SPRUCE(8412726, EnumVanillaWoodType.SPRUCE),
    BIRCH(14139781, EnumVanillaWoodType.BIRCH),
    JUNGLE(11632732, EnumVanillaWoodType.JUNGLE),
    ACACIA(12215095, EnumVanillaWoodType.ACACIA),
    BIG_OAK(4599061, EnumVanillaWoodType.DARK_OAK);

    private final IWoodType woodType;
    private final int color;

    VanillaPlanks(int color, IWoodType woodType) {
        this.color = color;
        this.woodType = woodType;
    }

    @Override
    public String getDesignMaterialName() {
        return Translator.translateToLocal(
                "extratrees.block.planks.vanilla."
                        + name().toLowerCase()
        );
    }

    @Override
    public String getDescription() {
        return Translator.translateToLocal(
                "extratrees.block.planks.vanilla."
                        + name().toLowerCase()
                        + ".desc"
        );
    }

    @Override
    public String getPlankTextureName() {
        return "minecraft:blocks/planks_" + name().toLowerCase();
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public TextureAtlasSprite getSprite() {
        ResourceLocation texture = ResourceLocation.tryParse(
                getPlankTextureName()
        );

        if (texture == null) {
            throw new IllegalStateException(
                    "Invalid plank texture location: " + getPlankTextureName()
            );
        }

        return Minecraft.getInstance()
                .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                .apply(texture);
    }

    @Override
    public int getColour() {
        return color;
    }

    @Override
    public IWoodType getWoodType() {
        return woodType;
    }

    @Override
    public ItemStack getStack() {
        return getStack(true);
    }

    @Override
    public ItemStack getStack(boolean fireproof) {
        return TreeManager.woodAccess.getStack(
                woodType,
                WoodBlockKind.PLANKS,
                fireproof
        );
    }
}
