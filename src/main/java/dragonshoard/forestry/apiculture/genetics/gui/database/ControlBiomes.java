
package dragonshoard.forestry.apiculture.genetics.gui.database;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.forestry.core.gui.Attribute;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.ITooltip;
import dragonshoard.forestry.core.gui.Tooltip;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.geometry.Area;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

public class ControlBiomes extends Control implements ITooltip {

    private final List<Biome> tolerated;

    public ControlBiomes(
            IWidget parent,
            int x,
            int y,
            int width,
            int height
    ) {
        super(parent, x, y, width * 16, height * 16);

        tolerated = new ArrayList<>();

        addAttribute(Attribute.MOUSE_OVER);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(
            Tooltip tooltip,
            net.minecraft.world.item.TooltipFlag tooltipFlag
    ) {
        if (tolerated.isEmpty()) {
            return;
        }

        int x = (int) (getRelativeMousePosition().xPos() / 16.0F);
        int y = (int) (getRelativeMousePosition().yPos() / 16.0F);

        int index = x + y * 8;

        if (index < 0 || index >= tolerated.size()) {
            return;
        }

        Biome biome = tolerated.get(index);
        ResourceLocation biomeKey = ForgeRegistries.BIOMES.getKey(biome);

        if (biomeKey != null) {
            String translationKey = "biome."
                    + biomeKey.getNamespace()
                    + "."
                    + biomeKey.getPath().replace('/', '.');

            tooltip.add(
                    Component.translatable(translationKey).getString()
            );
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderForeground(int guiWidth, int guiHeight) {
        for (int i = 0; i < tolerated.size(); ++i) {
            int x = i % 8 * 16;
            int y = i / 8 * 16;

            Biome biome = tolerated.get(i);

            if (biome != null) {
                // TODO: Find the appropriate biome color.
            }

            CraftGUI.RENDER.texture(
                    CraftGUITexture.BUTTON,
                    new Area(x, y, 16, 16)
            );
        }
    }

    public void setSpecies(
            dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies species
    ) {
        tolerated.clear();

        // The original implementation did not populate the tolerated
        // biome list. That behavior is intentionally left unchanged.
    }
}
