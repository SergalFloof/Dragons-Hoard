package dragonshoard.arboretum.genetics.gui.analyst;

import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.ITitledWidget;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.analyst.AnalystConstants;
import dragonshoard.arboretum.api.genetics.analyst.IAnalystManager;
import dragonshoard.arboretum.api.genetics.analyst.IBiologyPlugin;
import dragonshoard.arboretum.core.gui.controls.ControlTextCentered;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.core.util.Translator;
import net.minecraft.ChatFormatting;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AnalystPageBiology<T extends IIndividual> extends Control implements ITitledWidget {

    public AnalystPageBiology(
            IWidget parent,
            IArea area,
            T ind,
            IBiologyPlugin<T> plugin,
            IAnalystManager analystManager) {

        super(parent, area);
        setColor(0x006666);

        int y = 4;

        new ControlTextCentered(
                this,
                y,
                ChatFormatting.UNDERLINE + getTitle()
        ).setColor(getColor());

        y += 12;
        y = plugin.addBiologyPages(ind, this, y, analystManager);

        setSize(new Point(getWidth(), y));
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(AnalystConstants.BIOLOGY_KEY);
    }
}