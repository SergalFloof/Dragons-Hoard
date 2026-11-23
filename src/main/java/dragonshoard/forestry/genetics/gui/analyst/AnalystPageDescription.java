package dragonshoard.forestry.genetics.gui.analyst;

import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.analyst.AnalystConstants;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.utils.Translator;


import net.minecraft.ChatFormatting;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AnalystPageDescription extends Control implements ITitledWidget {

    public AnalystPageDescription(IWidget parent, IArea area, IIndividual ind) {
        super(parent, area);

        setColor(3355443);

        int y = 4;

        IAlleleSpecies species = ind.getGenome().getPrimary();

        String branchBinomial = species.getBranch().getScientific();
        String desc = species.getDescription();

        StringBuilder descBody =
                new StringBuilder(ChatFormatting.ITALIC.toString());

        String descSig = "";

        if (desc == null
                || desc.isEmpty()
                || desc.contains("for.description")
                || desc.contains(".desc")) {

            // No usable description is available.
        } else {
            String[] descStrings = desc.split("\\|");

            descBody.append(descStrings[0]);

            for (int i = 1; i < descStrings.length - 1; ++i) {
                descBody.append(' ').append(descStrings[i]);
            }

            if (descStrings.length > 1) {
                descSig = descStrings[descStrings.length - 1];
            }
        }

        String authority = species.getAuthority();

        if (authority.contains("Binnie")) {
            authority = ChatFormatting.DARK_BLUE.toString()
                    + ChatFormatting.BOLD + authority;
        }

        if (authority.contains("Sengir")) {
            authority = ChatFormatting.DARK_GREEN.toString()
                    + ChatFormatting.BOLD + authority;
        }

        if (authority.contains("MysteriousAges")) {
            authority = ChatFormatting.DARK_PURPLE.toString()
                    + ChatFormatting.BOLD + authority;
        }

        new ControlTextCentered(
                this,
                y,
                ChatFormatting.UNDERLINE + getTitle()
        ).setColor(getColor());

        y += 16;

        new ControlTextCentered(
                this,
                y,
                species.getAlleleName() + ChatFormatting.RESET
        ).setColor(getColor());

        y += 10;

        new ControlTextCentered(
                this,
                y,
                ChatFormatting.ITALIC
                        + branchBinomial
                        + ' '
                        + species.getBinomial()
                        + ChatFormatting.RESET
        ).setColor(getColor());

        y += 20;

        String discovered =
                Translator.translateToLocal(
                        AnalystConstants.DESCRIPTION_KEY + ".discovered"
                )
                + ' '
                + ChatFormatting.BOLD
                + authority
                + ChatFormatting.RESET;

        new ControlTextCentered(
                this,
                y,
                discovered
        ).setColor(getColor());

        y += (int) (
                3.0f + CraftGUI.RENDER.textHeight(discovered, getWidth())
        );

        new ControlTextCentered(
                this,
                y,
                Translator.translateToLocal(
                        AnalystConstants.DESCRIPTION_KEY + ".complexity"
                )
                + ": "
                + species.getComplexity()
        ).setColor(getColor());

        y += 26;

        ControlText descText = new ControlText(
                this,
                new Area(8, y, getWidth() - 16, 0),
                descBody.toString() + ChatFormatting.RESET,
                TextJustification.TOP_CENTER
        );

        IWidget signatureText = new ControlText(
                this,
                new Area(8, y, getWidth() - 16, 0),
                descSig + ChatFormatting.RESET,
                TextJustification.BOTTOM_RIGHT
        );

        descText.setColor(getColor());
        signatureText.setColor(getColor());

        int descHeight = CraftGUI.RENDER.textHeight(
                descText.getValue(),
                descText.getSize().xPos()
        );

        signatureText.setPosition(
                new Point(
                        signatureText.getPosition().xPos(),
                        descText.getPosition().yPos() + descHeight + 10
                )
        );

        setSize(
                new Point(
                        getWidth(),
                        20 + signatureText.getYPos()
                )
        );
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(
                AnalystConstants.DESCRIPTION_KEY + ".title"
        );
    }
}