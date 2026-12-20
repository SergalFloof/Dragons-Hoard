package dragonshoard.arboretum.botany.gui.database;

import dragonshoard.arboretum.api.botany.genetics.IColorMix;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.database.DatabaseConstants;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITextureSheet;
import dragonshoard.arboretum.core.gui.resource.textures.StandardTexture;
import dragonshoard.arboretum.core.gui.resource.textures.Texture;
import dragonshoard.core.util.Translator;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlColorMixSymbol extends Control implements ITooltip {
    private static final Texture MUTATION_PLUS =
            new StandardTexture(2, 94, 16, 16, CraftGUITextureSheet.CONTROLS);

    private static final Texture MUTATION_ARROW =
            new StandardTexture(20, 94, 32, 16, CraftGUITextureSheet.CONTROLS);

    private final IColorMix value;
    private final int type;

    protected ControlColorMixSymbol(IWidget parent, int x, int y, int type, IColorMix value) {
        super(parent, x, y, 16 + type * 16, 16);
        this.value = value;
        this.type = type;
        addAttribute(Attribute.MOUSE_OVER);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        super.onRenderBackground(guiWidth, guiHeight);

        if (type == 0) {
            CraftGUI.RENDER.texture(MUTATION_PLUS, Point.ZERO);
        } else {
            CraftGUI.RENDER.texture(MUTATION_ARROW, Point.ZERO);
        }
    }

    @Override
    public void getTooltip(Tooltip tooltip, TooltipFlag tooltipFlag) {
        if (type == 1) {
            float chance = value.getChance();
            tooltip.add(Translator.translateToLocalFormatted(
                    DatabaseConstants.BOTANY_CONTROL_KEY + ".color_mix_symbol.chance",
                    chance
            ));
        }
    }
}