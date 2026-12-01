
package dragonshoard.forestry.apiculture.genetics.gui.analyst;

import java.util.List;

import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.analyst.IAnalystManager;
import dragonshoard.forestry.api.genetics.analyst.IAnalystPagePlugin;
import dragonshoard.forestry.api.apiculture.IBee;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class AnalystPagePlugin implements IAnalystPagePlugin<IBee> {

    @Override
    public boolean handles(IIndividual individual) {
        return individual instanceof IBee;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void addAnalystPages(
            IBee individual,
            IWidget parent,
            IArea pageSize,
            List<ITitledWidget> analystPages,
            IAnalystManager analystManager
    ) {
        analystPages.add(
                new AnalystPageBeeProducts(
                        parent,
                        pageSize,
                        individual,
                        analystManager
                )
        );
    }
}
