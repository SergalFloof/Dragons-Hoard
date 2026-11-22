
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


import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ControlFurtherMutation extends ControlMutation {

    private final IAlleleSpecies resolute;

    public ControlFurtherMutation(
            IWidget parent,
            int x,
            int y,
            IMutation mutation,
            float specificChance,
            IBreedingSystem system,
            IAlleleSpecies firstSpecies,
            IAlleleSpecies secondSpecies,
            IAlleleSpecies resolute
    ) {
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

        this.resolute = resolute;

        addTooltip(resolute.getAlleleName());

        String combination =
                firstSpecies.getAlleleName() + " + " + secondSpecies.getAlleleName();
        addTooltip(combination);

        String chance =
                getMutationColour(mutation.getBaseChance()).getCode()
                        + (int) mutation.getBaseChance()
                        + "% "
                        + Translator.translateToLocal(
                                AnalystConstants.MUTATIONS_KEY + ".chance"
                        );

        if (specificChance != mutation.getBaseChance()) {
            chance += getMutationColour(specificChance).getCode()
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
        RenderSystem.enableBlend();

        RenderUtil.drawItem(
                Point.ZERO,
                system.getDefaultMember(secondSpecies.getUID())
        );

        RenderUtil.drawItem(
                new Point(28, 0),
                system.getDefaultMember(resolute.getUID())
        );

        RenderSystem.disableBlend();

        RenderUtil.setColour(
                getMutationColour(mutation.getBaseChance()).getColor()
        );

        if (specificChance != mutation.getBaseChance()) {
            drawSprite(Genetics.getIcons().getIconArrow0());

            RenderUtil.setColour(
                    getMutationColour(specificChance).getColor()
            );

            drawSprite(Genetics.getIcons().getIconArrow1());
        } else {
            drawSprite(Genetics.getIcons().getIconArrow());
        }
    }
}
