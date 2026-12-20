package dragonshoard.arboretum.apiculture.genetics.gui.analyst;

import java.util.List;

import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.ITitledWidget;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.analyst.IAnalystManager;
import dragonshoard.arboretum.api.genetics.analyst.IAnalystPagePlugin;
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
