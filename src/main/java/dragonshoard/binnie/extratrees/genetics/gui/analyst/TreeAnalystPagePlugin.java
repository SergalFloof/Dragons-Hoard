
package dragonshoard.binnie.extratrees.genetics.gui.analyst;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.analyst.AnalystConstants;
import dragonshoard.forestry.api.genetics.analyst.IAnalystManager;
import dragonshoard.forestry.api.genetics.analyst.IAnalystPagePlugin;
import dragonshoard.forestry.api.genetics.analyst.IBiologyPlugin;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.utils.TimeUtil;
import dragonshoard.forestry.core.utils.Translator;


import net.minecraft.ChatFormatting;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

public class TreeAnalystPagePlugin implements IAnalystPagePlugin<ITree> {

    @Override
    public boolean handles(IIndividual individual) {
        return individual instanceof ITree;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void addAnalystPages(
            ITree individual,
            IWidget parent,
            IArea pageSize,
            List<ITitledWidget> analystPages,
            IAnalystManager analystManager
    ) {
        analystPages.add(
                new AnalystPageFruit(parent, pageSize, individual, analystManager)
        );

        analystPages.add(
                new AnalystPageWood(parent, pageSize, individual, analystManager)
        );

        analystPages.add(
                analystManager.createBiologyPage(
                        parent,
                        pageSize,
                        individual,
                        new BiologyPlugin()
                )
        );

        analystPages.add(
                new AnalystPageGrowth(parent, pageSize, individual)
        );
    }

    private static class BiologyPlugin implements IBiologyPlugin<ITree> {

        @Override
        @OnlyIn(Dist.CLIENT)
        public int addBiologyPages(
                ITree tree,
                IWidget parent,
                int y,
                IAnalystManager analystManager
        ) {
            IBreedingSystem treeSystem =
                    ForestryManagerBase.getManager(ManagerGenetics.class)
                            .getSystem(TreeManager.treeRoot);

            String alleleName = treeSystem.getAlleleName(
                    EnumTreeChromosome.SAPPINESS,
                    tree.getGenome().getActiveAllele(
                            EnumTreeChromosome.SAPPINESS
                    )
            );

            new ControlTextCentered(
                    parent,
                    y,
                    ChatFormatting.ITALIC
                            + Translator.translateToLocalFormatted(
                                    AnalystConstants.BIOLOGY_KEY + ".sappiness",
                                    alleleName
                            )
            ).setColor(parent.getColor());

            y += 20;

            int fertility = (int) (1.0F / tree.getGenome().getFertility());

            if (fertility > 1) {
                new ControlTextCentered(
                        parent,
                        y,
                        Translator.translateToLocalFormatted(
                                AnalystConstants.BIOLOGY_KEY + ".fertility.leaves",
                                fertility
                        )
                ).setColor(parent.getColor());
            } else {
                new ControlTextCentered(
                        parent,
                        y,
                        Translator.translateToLocal(
                                AnalystConstants.BIOLOGY_KEY + ".fertility.leaf"
                        )
                ).setColor(parent.getColor());
            }

            y += 22;

            int butterflySpawn = Math.round(
                    Constants.SPAWN_KOEF
                            / (tree.getGenome().getSappiness()
                            * tree.getGenome().getYield() * 0.5F)
            );

            new ControlTextCentered(
                    parent,
                    y,
                    Translator.translateToLocalFormatted(
                            AnalystConstants.BIOLOGY_KEY + ".mothSpawn.perLeaf",
                            TimeUtil.getTimeString(butterflySpawn)
                    )
            ).setColor(parent.getColor());

            y += 34;

            new ControlTextCentered(
                    parent,
                    y,
                    Translator.translateToLocal(
                            AnalystConstants.BIOLOGY_KEY + ".plantTypes"
                    )
            ).setColor(parent.getColor());

            y += 12;

            new ControlTextCentered(
                    parent,
                    y,
                    ChatFormatting.ITALIC
                            + tree.getGenome().getPrimary()
                                    .getPlantType().toString()
            ).setColor(parent.getColor());

            return y;
        }
    }
}
