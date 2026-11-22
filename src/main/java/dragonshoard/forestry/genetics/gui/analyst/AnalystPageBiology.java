package dragonshoard.forestry.genetics.gui.analyst;

import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.analyst.AnalystConstants;
import dragonshoard.forestry.api.genetics.analyst.IAnalystManager;
import dragonshoard.forestry.api.genetics.analyst.IBiologyPlugin;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.utils.Translator;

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