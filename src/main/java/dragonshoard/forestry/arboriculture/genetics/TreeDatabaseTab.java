
package dragonshoard.forestry.arboriculture.genetics;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.arboriculture.EnumFruitFamily;
import dragonshoard.forestry.api.arboriculture.EnumGermlingType;
import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.IAlleleFruit;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.genetics.DatabaseMode;
import dragonshoard.forestry.api.genetics.IAlleleInteger;
import dragonshoard.forestry.api.genetics.IDatabaseTab;
import dragonshoard.forestry.api.genetics.IFruitFamily;
import dragonshoard.forestry.api.gui.GuiConstants;
import dragonshoard.forestry.api.gui.GuiElementAlignment;
import dragonshoard.forestry.api.gui.IDatabaseElement;
import dragonshoard.forestry.api.gui.style.ITextStyle;
import dragonshoard.forestry.arboriculture.genetics.alleles.AlleleFruits;
import dragonshoard.forestry.core.gui.elements.GuiElementFactory;
import dragonshoard.forestry.core.utils.Translator;

@OnlyIn(Dist.CLIENT)
public class TreeDatabaseTab implements IDatabaseTab<ITree> {
    private final DatabaseMode mode;

    TreeDatabaseTab(DatabaseMode mode) {
        this.mode = mode;
    }

    @Override
    public DatabaseMode getMode() {
        return mode;
    }

    @Override
    public void createElements(
            IDatabaseElement container,
            ITree tree,
            ItemStack itemStack) {

        IAlleleTreeSpecies primarySpecies =
                tree.getGenome().getPrimary();

        IAlleleTreeSpecies species =
                mode == DatabaseMode.ACTIVE
                        ? primarySpecies
                        : tree.getGenome().getSecondary();

        ITextStyle speciesStyle =
                GuiElementFactory.INSTANCE.getStateStyle(
                        species.isDominant()
                );

        container.label(
                Translator.translateToLocal(
                        "for.gui.database.tab."
                        + (mode == DatabaseMode.ACTIVE
                                ? "active"
                                : "inactive")
                        + "_species.name"
                ),
                GuiElementAlignment.TOP_CENTER,
                GuiElementFactory.DATABASE_TITLE
        );

        container.addLine(
                Translator.translateToLocal("for.gui.species"),
                EnumTreeChromosome.SPECIES
        );

        container.addLine(
                Translator.translateToLocal("for.gui.saplings"),
                EnumTreeChromosome.FERTILITY
        );

        container.addLine(
                Translator.translateToLocal("for.gui.maturity"),
                EnumTreeChromosome.MATURATION
        );

        container.addLine(
                Translator.translateToLocal("for.gui.height"),
                EnumTreeChromosome.HEIGHT
        );

        container.addLine(
                Translator.translateToLocal("for.gui.girth"),
                (IAlleleInteger girth, Boolean active) ->
                        String.format(
                                Locale.ROOT,
                                "%sx%s",
                                girth.getValue(),
                                girth.getValue()
                        ),
                EnumTreeChromosome.GIRTH
        );

        container.addLine(
                Translator.translateToLocal("for.gui.yield"),
                EnumTreeChromosome.YIELD
        );

        container.addLine(
                Translator.translateToLocal("for.gui.sappiness"),
                EnumTreeChromosome.SAPPINESS
        );

        container.addLine(
                Translator.translateToLocal("for.gui.effect"),
                EnumTreeChromosome.EFFECT
        );

        container.addLine(
                Translator.translateToLocal("for.gui.native"),
                Translator.translateToLocal(
                        "for.gui."
                        + species.getPlantType().toLowerCase(Locale.ENGLISH)
                ),
                species.isDominant()
        );

        container.label(
                Translator.translateToLocal("for.gui.supports"),
                GuiElementAlignment.TOP_CENTER,
                GuiConstants.UNDERLINED_STYLE
        );

        List<IFruitFamily> families =
                new ArrayList<>(species.getSuitableFruit());

        for (IFruitFamily fruitFamily : families) {
            container.label(
                    fruitFamily.getName(),
                    GuiElementAlignment.TOP_CENTER,
                    speciesStyle
            );
        }

        IAlleleFruit fruit =
                (IAlleleFruit) (
                        mode == DatabaseMode.ACTIVE
                                ? tree.getGenome().getActiveAllele(
                                        EnumTreeChromosome.FRUITS)
                                : tree.getGenome().getInactiveAllele(
                                        EnumTreeChromosome.FRUITS)
                );

        ITextStyle textStyle =
                GuiElementFactory.INSTANCE.getStateStyle(
                        fruit.isDominant()
                );

        container.label(
                Translator.translateToLocal("for.gui.fruits"),
                GuiElementAlignment.TOP_CENTER,
                GuiConstants.UNDERLINED_STYLE
        );

        String strike = "";

        if (!species.getSuitableFruit().contains(
                fruit.getProvider().getFamily())
                && fruit != AlleleFruits.fruitNone) {
            strike = ChatFormatting.STRIKETHROUGH.toString();
        }

        container.label(
                strike + fruit.getProvider().getDescription(),
                GuiElementAlignment.TOP_CENTER,
                textStyle
        );

        IFruitFamily family = fruit.getProvider().getFamily();

        if (family != null
                && !family.getUID().equals(EnumFruitFamily.NONE.getUID())) {

            container.label(
                    Translator.translateToLocal("for.gui.family"),
                    GuiElementAlignment.TOP_CENTER,
                    GuiConstants.UNDERLINED_STYLE
            );

            container.label(
                    family.getName(),
                    GuiElementAlignment.TOP_CENTER,
                    textStyle
            );
        }
    }

    @Override
    public ItemStack getIconStack() {
        return TreeDefinition.Cherry.getMemberStack(
                mode == DatabaseMode.ACTIVE
                        ? EnumGermlingType.SAPLING
                        : EnumGermlingType.POLLEN
        );
    }
}
