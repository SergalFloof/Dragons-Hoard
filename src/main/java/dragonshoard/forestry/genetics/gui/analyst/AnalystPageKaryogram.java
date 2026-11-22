package dragonshoard.forestry.genetics.gui.analyst;

import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.api.genetics.analyst.AnalystConstants;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.core.utils.Translator;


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