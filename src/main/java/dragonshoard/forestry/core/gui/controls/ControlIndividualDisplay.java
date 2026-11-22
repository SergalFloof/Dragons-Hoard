package dragonshoard.forestry.core.gui.controls;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.core.gui.ITooltip;
import dragonshoard.forestry.core.gui.Tooltip;
import dragonshoard.forestry.core.gui.minecraft.control.ControlItemDisplay;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlIndividualDisplay extends ControlItemDisplay implements ITooltip {

    public ControlIndividualDisplay(
            final IWidget parent,
            final int x,
            final int y,
            final IIndividual individual
    ) {
        this(parent, x, y, 16, individual);
    }

    public ControlIndividualDisplay(
            final IWidget parent,
            final int x,
            final int y,
            final int size,
            final IIndividual individual
    ) {
        super(parent, x, y, size);

        final IBreedingSystem system = Binnie.GENETICS.getSystem(
                individual.getGenome().getSpeciesRoot()
        );

        if (system != null) {
            this.setItemStack(
                    system.getSpeciesRoot().getMemberStack(
                            individual,
                            system.getDefaultType()
                    )
            );
        }

        this.setTooltip();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(
            final Tooltip tooltip,
            final TooltipFlag tooltipFlag
    ) {
        final ItemStack stack = this.getItemStack();

        if (stack.isEmpty()) {
            return;
        }

        final IIndividual individual =
                AlleleManager.alleleRegistry.getIndividual(stack);

        if (individual == null) {
            return;
        }

        tooltip.add(
                individual.getGenome().getPrimary().getAlleleName()
        );
    }
}