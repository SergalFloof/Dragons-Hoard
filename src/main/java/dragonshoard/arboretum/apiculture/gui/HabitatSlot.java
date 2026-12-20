package dragonshoard.arboretum.apiculture.gui;

import java.util.Collection;
import java.util.Collections;
import java.util.Locale;

import dragonshoard.arboretum.core.gui.tooltips.ToolTip;
import dragonshoard.arboretum.core.gui.widgets.Widget;
import dragonshoard.arboretum.core.gui.widgets.WidgetManager;
import dragonshoard.arboretum.core.render.TextureManagerForestry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HabitatSlot extends Widget {
    private final Collection<TagKey<Biome>> biomes;
    private final String name;
    private final String iconIndex;

    public boolean isActive = false;

    public HabitatSlot(
            WidgetManager widgetManager,
            int xPos,
            int yPos,
            String name,
            Collection<TagKey<Biome>> biomes
    ) {
        super(widgetManager, xPos, yPos);
        this.biomes = biomes;
        this.name = name;
        this.iconIndex = "habitats/" + name.toLowerCase(Locale.ENGLISH);
    }

    @Override
    public ToolTip getToolTip(int mouseX, int mouseY) {
        ToolTip tooltip = new ToolTip();
        tooltip.add(name);
        return tooltip;
    }

    public TextureAtlasSprite getIcon() {
        return TextureManagerForestry.getInstance().getDefault(iconIndex);
    }

    public void setActive(Collection<TagKey<Biome>> biomes) {
        isActive = !Collections.disjoint(this.biomes, biomes);
    }

    @Override
    public void draw(GuiGraphics graphics, int startX, int startY) {
        float color = isActive ? 1.0F : 0.2F;
        graphics.setColor(color, color, color, isActive ? 1.0F : 0.2F);

        TextureAtlasSprite icon = getIcon();
        graphics.blit(
                startX + xPos,
                startY + yPos,
                0,
                16,
                16,
                icon
        );

        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}