
package dragonshoard.arboretum.lepidopterology.genetics.gui.analyst;

import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.ITitledWidget;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.analyst.AnalystConstants;
import dragonshoard.arboretum.api.lepidopterology.IButterfly;
import dragonshoard.arboretum.core.gui.controls.ControlIndividualDisplay;
import dragonshoard.arboretum.core.gui.controls.ControlTextCentered;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.core.util.Translator;
import net.minecraft.ChatFormatting;

public class AnalystPageSpecimen extends Control implements ITitledWidget {

    public AnalystPageSpecimen(IWidget parent, IArea area, IButterfly ind) {
        super(parent, area);

        setColor(3355443);

        int y = 4;

        new ControlTextCentered(
                this,
                y,
                ChatFormatting.UNDERLINE + getTitle()
        ).setColor(getColor());

        y += 12;

        int width = Math.round((getWidth() - 16) * ind.getSize());

        new ControlIndividualDisplay(
                this,
                (getWidth() - width) / 2,
                y + (getWidth() - width) / 2,
                width,
                ind
        );
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(
                AnalystConstants.SPECIMEN_KEY + ".title"
        );
    }
}
