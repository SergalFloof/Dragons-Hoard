package dragonshoard.arboretum.genetics.gui.analyst;

import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.ITitledWidget;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.genetics.analyst.AnalystConstants;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.gui.controls.ControlTextCentered;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.core.util.Translator;
import net.minecraft.ChatFormatting;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AnalystPageKaryogram extends Control implements ITitledWidget {

    public AnalystPageKaryogram(
            IWidget parent,
            IArea area,
            IIndividual ind) {

        super(parent, area);

        setColor(10040319);

        int y = 4;

        new ControlTextCentered(
                this,
                y,
                ChatFormatting.UNDERLINE + getTitle()
        ).setColor(getColor());

        y += 16;
        y += 8;

        ISpeciesRoot root = ind.getGenome().getSpeciesRoot();

        IBreedingSystem system =
                ForestryManagerBase.getManager(ManagerGenetics.class)
                        .getSystem(root);

        int maxBiomePerLine =
                (int) ((getWidth() + 4.0f - 16.0f) / 22.0f);

        int karyogramX =
                (getWidth() - (
                        Math.min(
                                maxBiomePerLine,
                                system.getActiveKaryotype().size()
                        ) * 18 - 4
                )) / 2;

        int dx = 0;
        int dy = 0;
        int remaining = system.getActiveKaryotype().size();

        for (IChromosomeType type : system.getActiveKaryotype()) {

            new ControlAnalystChromosome(
                    this,
                    karyogramX + dx,
                    y + dy,
                    root,
                    type,
                    ind.getGenome().getActiveAllele(type),
                    ind.getGenome().getInactiveAllele(type)
            );

            dx += 22;

            if (dx >= 22 * maxBiomePerLine - 22) {

                remaining -= maxBiomePerLine - 1;

                if (remaining < maxBiomePerLine) {
                    karyogramX +=
                            (maxBiomePerLine - 1 - remaining) * 22 / 2.0f;
                }

                dx = 0;
                dy += 28;
            }
        }
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(
                AnalystConstants.KARYOGRAM_KEY + ".title"
        );
    }
}