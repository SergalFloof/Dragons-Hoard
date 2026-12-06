
package dragonshoard.forestry.lepidopterology.genetics.gui.analyst;

import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.analyst.AnalystConstants;
import dragonshoard.forestry.api.lepidopterology.IButterfly;
import dragonshoard.forestry.core.gui.controls.ControlIndividualDisplay;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.utils.Translator;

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
