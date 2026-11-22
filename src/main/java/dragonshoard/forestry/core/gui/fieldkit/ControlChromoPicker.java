package dragonshoard.forestry.core.gui.fieldkit;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.core.gui.Attribute;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.ITooltip;
import dragonshoard.forestry.core.gui.Tooltip;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.events.EventValueChanged;
import dragonshoard.forestry.core.gui.events.EventWidget;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.resource.textures.StandardTexture;
import dragonshoard.forestry.core.gui.resource.textures.Texture;
import dragonshoard.forestry.core.texture.ForestryCoreTexture;
import dragonshoard.forestry.api.genetics.IChromosomeType;

import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public class ControlChromoPicker extends Control implements ITooltip {

    private final Texture selected;
    private final Texture texture;
    private final IChromosomeType type;
    private final ControlChromosome parent;

    public ControlChromoPicker(
            final ControlChromosome parent,
            final int x,
            final int y,
            final IChromosomeType chromo
    ) {
        super(parent, x, y, 16, 16);

        this.selected = new StandardTexture(
                160, 18, 16, 16,
                ForestryCoreTexture.GUI_PUNNETT
        );

        this.texture = new StandardTexture(
                160, 34, 16, 16,
                ForestryCoreTexture.GUI_PUNNETT
        );

        this.type = chromo;
        this.parent = parent;

        this.addAttribute(Attribute.MOUSE_OVER);

        this.addSelfEventHandler(EventWidget.StartMouseOver.class, event ->
                this.callEvent(
                        new EventValueChanged<Object>(
                                this.getWidget(),
                                this.type
                        )
                )
        );

        this.addSelfEventHandler(EventWidget.EndMouseOver.class, event ->
                this.callEvent(
                        new EventValueChanged<Object>(
                                this.getWidget(),
                                null
                        )
                )
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(
            final int guiWidth,
            final int guiHeight
    ) {
        super.onRenderBackground(guiWidth, guiHeight);

        final Texture currentTexture = this.isMouseOver()
                ? this.selected
                : this.texture;

        CraftGUI.RENDER.texture(currentTexture, Point.ZERO);
    }

    @Override
    public void getTooltip(
            final Tooltip tooltip,
            final TooltipFlag tooltipFlag
    ) {
        tooltip.add(
                Binnie.GENETICS
                        .getSystem(this.parent.getRoot())
                        .getChromosomeName(this.type)
        );
    }

    @Nullable
    @Override
    public ControlChromosome getParent() {
        return this.parent;
    }
}