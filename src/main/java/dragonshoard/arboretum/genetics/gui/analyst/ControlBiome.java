package dragonshoard.arboretum.genetics.gui.analyst;

import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.biome.Biome;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.Tags;
import net.minecraftforge.registries.ForgeRegistries;

public class ControlBiome extends Control implements ITooltip {

    private final Biome biome;
    private String iconCategory;

    public ControlBiome(
            IWidget parent,
            int x,
            int y,
            int w,
            int h,
            Biome biome
    ) {
        super(parent, x, y, w, h);
        this.iconCategory = "plains";
        this.biome = biome;
    }

    private boolean hasTag(net.minecraft.tags.TagKey<Biome> tag) {
        return ForgeRegistries.BIOMES.getHolder(biome)
                .map(holder -> holder.is(tag))
                .orElse(false);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        super.onRenderBackground(guiWidth, guiHeight);

        if (hasTag(Tags.Biomes.IS_MOUNTAIN)
                || hasTag(BiomeTags.IS_HILL)) {
            iconCategory = "hills";
        }

        if (hasTag(Tags.Biomes.IS_SANDY)) {
            iconCategory = "desert";
        }

        if (hasTag(Tags.Biomes.IS_SNOWY)) {
            iconCategory = "snow";
        }

        if (hasTag(BiomeTags.IS_FOREST)) {
            iconCategory = "forest";
        }

        if (hasTag(Tags.Biomes.IS_SWAMP)) {
            iconCategory = "swamp";
        }

        if (hasTag(BiomeTags.IS_JUNGLE)) {
            iconCategory = "jungle";
        }

        if (hasTag(Tags.Biomes.IS_COLD)
                && hasTag(BiomeTags.IS_FOREST)) {
            iconCategory = "taiga";
        }

        if (hasTag(Tags.Biomes.IS_MUSHROOM)) {
            iconCategory = "mushroom";
        }

        if (hasTag(BiomeTags.IS_OCEAN)) {
            iconCategory = "ocean";
        }

        if (hasTag(BiomeTags.IS_NETHER)) {
            iconCategory = "nether";
        }

        if (hasTag(BiomeTags.IS_END)) {
            iconCategory = "end";
        }

        TextureAtlasSprite sprite =
                ForestryAPI.textureManager.getDefault(
                        "habitats/" + iconCategory
                );

        RenderUtil.drawGuiSprite(Point.ZERO, sprite);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(Tooltip tooltip, TooltipFlag tooltipFlag) {
        var biomeKey = ForgeRegistries.BIOMES.getKey(biome);

        if (biomeKey != null) {
            String biomeName = Component.translatable(
                    biomeKey.toLanguageKey("biome")
            ).getString();

            tooltip.add(
                    biomeName.replaceAll(
                            "(\\p{Ll})(\\p{Lu})",
                            "$1 $2"
                    )
            );
        }
    }
}