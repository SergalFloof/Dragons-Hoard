package dragonshoard.forestry.genetics.gui.analyst;

import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IMutation;
import dragonshoard.forestry.api.genetics.analyst.AnalystConstants;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.genetics.Genetics;


import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlResultantMutation extends ControlMutation {

    public ControlResultantMutation(
            IWidget parent,
            int x,
            int y,
            IMutation mutation,
            float specificChance,
            IBreedingSystem system,
            IAlleleSpecies firstSpecies,
            IAlleleSpecies secondSpecies) {

        super(
                parent,
                x,
                y,
                mutation,
                specificChance,
                system,
                firstSpecies,
                secondSpecies
        );

        String comb = firstSpecies.getAlleleName()
                + " + "
                + secondSpecies.getAlleleName();

        addTooltip(comb);

        String chance = getMutationColour(mutation.getBaseChance()).getCode()
                + (int) mutation.getBaseChance()
                + "% "
                + Translator.translateToLocal(
                        AnalystConstants.MUTATIONS_KEY + ".chance"
                );

        if (specificChance != mutation.getBaseChance()) {
            chance = chance
                    + getMutationColour(specificChance).getCode()
                    + " ("
                    + (int) specificChance
                    + "% "
                    + Translator.translateToLocal(
                            AnalystConstants.MUTATIONS_KEY + ".currently"
                    )
                    + ')';
        }

        addTooltip(chance);

        for (String condition : mutation.getSpecialConditions()) {
            addTooltip(condition);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {

        RenderUtil.drawItem(
                Point.ZERO,
                system.getDefaultMember(firstSpecies.getUID())
        );

        RenderUtil.drawItem(
                new Point(28, 0),
                system.getDefaultMember(secondSpecies.getUID())
        );

        if (specificChance != mutation.getBaseChance()) {

            RenderUtil.setColour(
                    getMutationColour(mutation.getBaseChance()).getColor()
            );

            drawSprite(Genetics.getIcons().getIconAdd0());

            RenderUtil.setColour(
                    getMutationColour(specificChance).getColor()
            );

            drawSprite(Genetics.getIcons().getIconAdd1());

        } else {

            RenderUtil.setColour(
                    getMutationColour(mutation.getBaseChance()).getColor()
            );

            drawSprite(Genetics.getIcons().getIconAdd());
        }
    }
}