package dragonshoard.forestry.core.gui.minecraft.control;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.core.gui.Attribute;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.ITooltip;
import dragonshoard.forestry.core.gui.KeyBindings;
import dragonshoard.forestry.core.gui.Tooltip;
import dragonshoard.forestry.core.gui.controls.core.Control;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ControlHelp extends Control implements ITooltip {

    public ControlHelp(final IWidget parent, final int x, final int y) {
        super(parent, x, y, 16, 16);
        this.addAttribute(Attribute.MOUSE_OVER);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        CraftGUI.RENDER.texture(CraftGUITexture.HELP_BUTTON, this.getArea());
    }

    @Override
    public void getTooltip(final Tooltip tooltip, TooltipFlag tooltipFlag) {
        this.getTooltip(tooltip);
    }

    @Override
    public void getHelpTooltip(final Tooltip tooltip, TooltipFlag tooltipFlag) {
        this.getTooltip(tooltip);
    }

    private void getTooltip(final Tooltip tooltip) {
        tooltip.setMaxWidth(140);
        tooltip.setType(Tooltip.Type.HELP);
        tooltip.add(Translator.translateToLocal(Constants.FORESTRY_LANG_PREFIX + ".gui.help.title"));
        tooltip.add(
        		Translator.translateToLocalFormatted(
                        Constants.FORESTRY_LANG_PREFIX + ".gui.help.desc",
                        KeyBindings.holdForHelpTooltips.getTranslatedKeyMessage().getString()
                )
        );
    }
}