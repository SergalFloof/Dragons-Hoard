package dragonshoard.forestry.genetics.gui.punnett;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.core.gui.Attribute;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.ITooltip;
import dragonshoard.forestry.core.gui.Tooltip;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.controls.core.IControlValue;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import dragonshoard.forestry.core.gui.resource.textures.PunnettGUITexture;

import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlChromosome extends Control
        implements IControlValue<IChromosomeType>, ITooltip {

    private IChromosomeType value;

    protected ControlChromosome(
            IWidget parent,
            int x,
            int y,
            IChromosomeType type) {

        super(parent, x, y, 16, 16);

        value = type;
        addAttribute(Attribute.MOUSE_OVER);
    }

    @Override
    public IChromosomeType getValue() {
        return value;
    }

    @Override
    public void setValue(IChromosomeType value) {
        this.value = value;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        CraftGUI.RENDER.texture(
                PunnettGUITexture.CHROMOSOME,
                getArea()
        );

        RenderUtil.setColour(16711680);

        CraftGUI.RENDER.texture(
                PunnettGUITexture.CHROMOSOME_OVERLAY,
                getArea()
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(Tooltip tooltip, TooltipFlag tooltipFlag) {
        if (value != null) {
            tooltip.add(value.getName());
        }
    }
}