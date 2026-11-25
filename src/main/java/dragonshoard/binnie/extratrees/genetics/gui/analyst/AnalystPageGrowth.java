
package dragonshoard.binnie.extratrees.genetics.gui.analyst;


import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.analyst.AnalystConstants;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.core.utils.TimeUtil;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.ChatFormatting;

public class AnalystPageGrowth extends Control implements ITitledWidget {

    public AnalystPageGrowth(IWidget parent, IArea area, IIndividual ind) {
        super(parent, area);

        setColor(3355443);

        int y = 4;

        new ControlTextCentered(
                this,
                y,
                ChatFormatting.UNDERLINE + getTitle()
        ).setColor(getColor());

        y += 12;

        if (ind instanceof ITree tree) {
            int maturationTime = tree.getGenome().getMaturationTime();

            new ControlTextCentered(
                    this,
                    y,
                    Translator.translateToLocal(
                            AnalystConstants.GROWTH_KEY + ".mature"
                    )
            ).setColor(getColor());

            y += 12;

            new ControlTextCentered(
                    this,
                    y,
                    ChatFormatting.BOLD
                            + TimeUtil.getTimeString(
                                    Math.round(1373.3999F * maturationTime)
                            )
            ).setColor(getColor());

            y += 22;

            IBreedingSystem treeSystem =
            		ForestryManagerBase.getManager(ManagerGenetics.class).getSystem(TreeManager.treeRoot);

            new ControlTextCentered(
                    this,
                    y,
                    ChatFormatting.ITALIC
                            + Translator.translateToLocal(
                                    AnalystConstants.GROWTH_KEY + ".height"
                            )
                            + ": "
                            + treeSystem.getAlleleName(
                                    EnumTreeChromosome.HEIGHT,
                                    tree.getGenome().getActiveAllele(
                                            EnumTreeChromosome.HEIGHT
                                    )
                            )
            ).setColor(getColor());

            y += 12;

            new ControlTextCentered(
                    this,
                    y,
                    ChatFormatting.ITALIC
                            + Translator.translateToLocal(
                                    AnalystConstants.GROWTH_KEY + ".girth"
                            )
                            + ": "
                            + treeSystem.getAlleleName(
                                    EnumTreeChromosome.GIRTH,
                                    tree.getGenome().getActiveAllele(
                                            EnumTreeChromosome.GIRTH
                                    )
                            )
            ).setColor(getColor());
        }
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(
                AnalystConstants.GROWTH_KEY + ".title"
        );
    }
}
