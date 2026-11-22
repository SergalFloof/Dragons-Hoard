package dragonshoard.forestry.core.gui.database;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.binnie.core.gui.database.ControlIndividualDisplay;
import dragonshoard.binnie.core.gui.database.EnumDiscoveryState;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;

import net.minecraft.ChatFormatting;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Objects;

@OnlyIn(Dist.CLIENT)
public class PageSpeciesOverview extends PageSpecies {

    private final ControlText controlName;
    private final ControlText controlScientific;
    private final ControlText controlAuthority;
    private final ControlText controlComplexity;
    private final ControlText controlDescription;
    private final ControlText controlSignature;
    private final ControlIndividualDisplay controlInd1;
    private final ControlIndividualDisplay controlInd2;

    public PageSpeciesOverview(
            final IWidget parent,
            final DatabaseTab tab
    ) {
        super(parent, tab);

        this.controlInd1 = new ControlIndividualDisplay(this, 5, 5);
        this.controlInd2 = new ControlIndividualDisplay(this, 123, 5);

        this.controlName = new ControlTextCentered(this, 8, "");
        this.controlScientific = new ControlTextCentered(this, 32, "");
        this.controlAuthority = new ControlTextCentered(this, 44, "");
        this.controlComplexity = new ControlTextCentered(this, 68, "");

        this.controlDescription = new ControlText(
                this,
                new Area(
                        8,
                        84,
                        this.getSize().xPos() - 16,
                        0
                ),
                "",
                TextJustification.MIDDLE_CENTER
        );

        this.controlSignature = new ControlText(
                this,
                new Area(
                        8,
                        84,
                        this.getSize().xPos() - 16,
                        0
                ),
                "",
                TextJustification.BOTTOM_RIGHT
        );
    }

    @Override
    public void onValueChanged(final IAlleleSpecies species) {
        this.controlInd1.setSpecies(species, EnumDiscoveryState.SHOW);
        this.controlInd2.setSpecies(species, EnumDiscoveryState.SHOW);

        final String branchBinomial = species.getBranch().getScientific();

        this.controlName.setValue(
                ChatFormatting.UNDERLINE + species.getAlleleName()
        );

        this.controlScientific.setValue(
                ChatFormatting.ITALIC
                        + branchBinomial
                        + ' '
                        + species.getBinomial()
        );

        this.controlAuthority.setValue(
                I18N.localise(DatabaseConstants.KEY + ".discovered")
                        + ": "
                        + ChatFormatting.BOLD
                        + species.getAuthority()
        );

        this.controlComplexity.setValue(
                I18N.localise(DatabaseConstants.KEY + ".overview.complexity")
                        + ": "
                        + species.getComplexity()
        );

        final String desc = species.getDescription();
        final StringBuilder descBody =
                new StringBuilder(ChatFormatting.ITALIC.toString());

        String descSig = "";

        if (desc == null
                || Objects.equals(desc, "")
                || desc.contains("for.description")
                || desc.contains(".desc")) {

            descBody.append(
                    I18N.localise(DatabaseConstants.KEY + ".no.description")
            );
        } else {
            final String[] descStrings = desc.split("\\|");

            descBody.append(descStrings[0]);

            for (int i = 1; i < descStrings.length - 1; ++i) {
                descBody.append(' ').append(descStrings[i]);
            }

            if (descStrings.length > 1) {
                descSig = descStrings[descStrings.length - 1];
            }
        }

        this.controlDescription.setValue(
                descBody.toString() + ChatFormatting.RESET
        );

        this.controlSignature.setValue(descSig);

        final int descHeight = CraftGUI.RENDER.textHeight(
                this.controlDescription.getValue(),
                this.controlDescription.getSize().xPos()
        );

        this.controlSignature.setPosition(
                new Point(
                        this.controlSignature.getPosition().xPos(),
                        this.controlDescription.getPosition().yPos()
                                + descHeight
                                + 10
                )
        );
    }
}