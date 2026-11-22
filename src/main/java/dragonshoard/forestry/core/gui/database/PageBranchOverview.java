package dragonshoard.forestry.core.gui.database;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IClassification;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.ChatFormatting;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@OnlyIn(Dist.CLIENT)
public class PageBranchOverview extends PageBranch {

    private final ControlText branchName;
    private final ControlText branchScientific;
    private final ControlText branchAuthority;
    private final List<ControlText> branchDescription;

    public PageBranchOverview(
            final IWidget parent,
            final DatabaseTab tab
    ) {
        super(parent, tab);

        this.branchDescription = new ArrayList<>();

        this.branchName = new ControlTextCentered(this, 8, "");
        this.branchScientific = new ControlTextCentered(this, 32, "");
        this.branchAuthority = new ControlTextCentered(this, 44, "");
    }

    @Override
    public void onValueChanged(final IClassification branch) {
        this.branchName.setValue(
                ChatFormatting.UNDERLINE
                        + Translator.translateToLocalFormatted(
                                DatabaseConstants.BRANCH_KEY + ".name",
                                branch.getName()
                        )
        );

        this.branchScientific.setValue(
                ChatFormatting.ITALIC
                        + Translator.translateToLocalFormatted(
                                DatabaseConstants.BRANCH_KEY + ".apidae",
                                branch.getScientific()
                        )
        );

        this.branchAuthority.setValue(
        		Translator.translateToLocalFormatted(
                        DatabaseConstants.BRANCH_KEY + ".discoveredBy",
                        ChatFormatting.BOLD
                                + branch.getMemberSpecies()[0].getAuthority()
                )
        );

        for (final ControlText widget : this.branchDescription) {
            this.deleteChild(widget);
        }

        this.branchDescription.clear();

        String desc = branch.getDescription();

        if (desc == null || Objects.equals(desc, "") || desc.contains("for.")) {
            desc = Translator.translateToLocal(
                    DatabaseConstants.BRANCH_KEY + ".noDesc"
            );
        }

        final StringBuilder line = new StringBuilder();
        final List<String> descLines = new ArrayList<>();

        for (final String word : desc.split(" ")) {
            if (RenderUtil.getTextWidth(line + " " + word) > 134) {
                descLines.add(
                        ChatFormatting.ITALIC
                                + line.toString()
                                + ChatFormatting.RESET
                );

                line.setLength(0);
            }

            line.append(' ').append(word);
        }

        descLines.add(line.toString());

        int i = 0;

        for (final String descriptionLine : descLines) {
            this.branchDescription.add(
                    new ControlTextCentered(
                            this,
                            84 + 12 * i++,
                            descriptionLine
                    )
            );
        }
    }
}