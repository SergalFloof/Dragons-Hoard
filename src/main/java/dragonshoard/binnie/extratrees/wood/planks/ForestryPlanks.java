
package dragonshoard.binnie.extratrees.wood.planks;

import dragonshoard.binnie.extratrees.wood.IFenceProvider;
import dragonshoard.forestry.api.arboriculture.EnumForestryWoodType;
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

public enum ForestryPlanks implements IPlankType, IFenceProvider {
    LARCH(14131085, EnumForestryWoodType.LARCH),
    TEAK(8223075, EnumForestryWoodType.TEAK),
    ACACIA(9745287, EnumForestryWoodType.ACACIA),
    LIME(13544048, EnumForestryWoodType.LIME),
    CHESTNUT(12298845, EnumForestryWoodType.CHESTNUT),
    WENGE(6182474, EnumForestryWoodType.WENGE),
    BAOBAB(9608290, EnumForestryWoodType.BAOBAB),
    SEQUOIA(10050135, EnumForestryWoodType.SEQUOIA),
    KAPOK(8156212, EnumForestryWoodType.KAPOK),
    EBONY(3946288, EnumForestryWoodType.EBONY),
    MAHOGANY(7749432, EnumForestryWoodType.MAHOGANY),
    BALSA(11117209, EnumForestryWoodType.BALSA),
    WILLOW(11710818, EnumForestryWoodType.WILLOW),
    WALNUT(6836802, EnumForestryWoodType.WALNUT),
    GREENHEART(5144156, EnumForestryWoodType.GREENHEART),
    CHERRY(11895348, EnumForestryWoodType.CHERRY),
    MAHOE(8362154, EnumForestryWoodType.MAHOE),
    POPLAR(13619074, EnumForestryWoodType.POPLAR),
    PALM(13271115, EnumForestryWoodType.PALM),
    PAPAYA(14470005, EnumForestryWoodType.PAPAYA),
    PINE(12885585, EnumForestryWoodType.PINE),
    PLUM(11364479, EnumForestryWoodType.PLUM),
    MAPLE(11431211, EnumForestryWoodType.MAPLE),
    CITRUS(10266653, EnumForestryWoodType.CITRUS),
    GIGANTEUM(5186590, EnumForestryWoodType.GIGANTEUM),
    IPE(5057822, EnumForestryWoodType.IPE),
    PADAUK(11756341, EnumForestryWoodType.PADAUK),
    COCOBOLO(7541506, EnumForestryWoodType.COCOBOLO),
    ZEBRAWOOD(10912334, EnumForestryWoodType.ZEBRAWOOD);

    private final IWoodType woodType;
    private final int color;

    ForestryPlanks(int color, IWoodType woodType) {
        this.color = color;
        this.woodType = woodType;
    }

    @Override
    public String getPlankTextureName() {
        return "forestry:blocks/wood/planks." + name().toLowerCase();
    }

    @Override
    public String getDesignMaterialName() {
        return Translator.translateToLocal(
                "extratrees.block.planks.dragonshoard.forestry."
                        + name().toLowerCase()
        );
    }

    @Override
    public String getDescription() {
        return Translator.translateToLocal(
                "extratrees.block.planks.dragonshoard.forestry."
                        + name().toLowerCase()
                        + ".desc"
        );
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
    public ItemStack getStack(boolean fireproof) {
        return TreeManager.woodAccess.getStack(
                woodType,
                WoodBlockKind.PLANKS,
                fireproof
        );
    }

    @Override
    public ItemStack getStack() {
        return getStack(true);
    }

    @Override
    public ItemStack getFence() {
        return TreeManager.woodAccess.getStack(
                woodType,
                WoodBlockKind.FENCE,
                false
        );
    }
}
