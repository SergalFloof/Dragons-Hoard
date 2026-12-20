
package dragonshoard.arboretum.genetics.machine.craftgui;

import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.api.core.genetics.IGene;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.controls.core.IControlValue;
import dragonshoard.arboretum.core.gui.events.EventMouse;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.arboretum.genetics.core.GeneticsTexture;
import dragonshoard.arboretum.genetics.genetics.Engineering;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlGene extends Control
        implements IControlValue<IGene>, ITooltip {

    private IGene gene;

    protected ControlGene(
            final IWidget parent,
            final int x,
            final int y,
            final IGene gene
    ) {
        super(parent, x, y, 16, 16);

        this.gene = gene;
        this.addAttribute(Attribute.MOUSE_OVER);

        this.addSelfEventHandler(EventMouse.Down.class, event -> {
            if (this.canFill(Window.get(this).getHeldItemStack())) {
                CompoundTag action = new CompoundTag();
                CompoundTag geneNBT = new CompoundTag();

                this.getValue().writeToNBT(geneNBT);
                action.put("gene", geneNBT);

                Window.get(this).sendClientAction("gene-select", action);
            }
        });
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(
            final Tooltip tooltip,
            final TooltipFlag tooltipFlag
    ) {
        IBreedingSystem system =
                ForestryManagerBase.getManager(ManagerGenetics.class)
                        .getSystem(this.gene.getSpeciesRoot());

        String chromosomeName =
                system.getChromosomeName(this.gene.getChromosome());

        tooltip.add(chromosomeName + ": " + this.gene.getName());

        if (this.isMouseOver()
                && this.canFill(Window.get(this).getHeldItemStack())) {

            tooltip.add("Left click to assign gene");

            IGene existingGene = Engineering.getGene(
                    Window.get(this).getHeldItemStack(),
                    this.gene.getChromosome().ordinal()
            );

            if (existingGene == null) {
                return;
            }

            String existingChromosomeName =
                    system.getChromosomeName(existingGene.getChromosome());

            tooltip.add(
                    "Will replace "
                            + existingChromosomeName
                            + ": "
                            + existingGene.getName()
            );
        }
    }

    private boolean canFill(final ItemStack stack) {
        return !stack.isEmpty()
                && stack.getCount() == 1
                && Engineering.isGeneAcceptor(stack)
                && Engineering.canAcceptGene(stack, this.getValue());
    }

    @Override
    public IGene getValue() {
        return this.gene;
    }

    @Override
    public void setValue(final IGene value) {
        this.gene = value;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(
            final int guiWidth,
            final int guiHeight
    ) {
        if (this.isMouseOver()
                && this.canFill(Window.get(this).getHeldItemStack())) {

            RenderUtil.drawSolidRect(this.getArea(), -1);
            RenderUtil.drawSolidRect(this.getArea().inset(1), -12303292);
        }

        RenderUtil.setColour(-1);
        RenderUtil.drawSprite(
                Point.ZERO,
                GeneticsTexture.dnaIcon.getSprite()
        );
    }
}
