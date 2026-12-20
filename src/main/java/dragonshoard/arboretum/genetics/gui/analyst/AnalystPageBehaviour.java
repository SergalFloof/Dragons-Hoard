package dragonshoard.arboretum.genetics.gui.analyst;

import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.ITitledWidget;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.analyst.AnalystConstants;
import dragonshoard.arboretum.api.genetics.analyst.IBehaviourPlugin;
import dragonshoard.arboretum.core.gui.controls.ControlTextCentered;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.core.util.Translator;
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