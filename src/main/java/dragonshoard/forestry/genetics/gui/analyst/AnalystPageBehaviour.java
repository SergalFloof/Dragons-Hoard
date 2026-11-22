package dragonshoard.forestry.genetics.gui.analyst;

import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.analyst.AnalystConstants;
import dragonshoard.forestry.api.genetics.analyst.IBehaviourPlugin;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.utils.Translator;


import net.minecraft.ChatFormatting;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AnalystPageBehaviour<T extends IIndividual> extends Control implements ITitledWidget {

    public AnalystPageBehaviour(
            IWidget parent,
            IArea area,
            T ind,
            IBehaviourPlugin<T> behaviourPlugin) {

        super(parent, area);
        setColor(0x660033);

        int y = 4;

        new ControlTextCentered(
                this,
                y,
                ChatFormatting.UNDERLINE + getTitle()
        ).setColor(getColor());

        y += 12;
        y = behaviourPlugin.addBehaviourPages(ind, this, y);
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(AnalystConstants.BEHAVIOUR_KEY);
    }
}