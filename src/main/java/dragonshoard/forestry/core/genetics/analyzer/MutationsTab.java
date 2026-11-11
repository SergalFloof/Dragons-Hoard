
package dragonshoard.forestry.core.genetics.analyzer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IBreedingTracker;
import dragonshoard.forestry.api.genetics.IGenome;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.IMutation;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.api.gui.GuiConstants;
import dragonshoard.forestry.api.gui.GuiElementAlignment;
import dragonshoard.forestry.api.gui.IDatabaseElement;
import dragonshoard.forestry.api.gui.IElementLayoutHelper;
import dragonshoard.forestry.core.gui.elements.GuiElementFactory;
import dragonshoard.forestry.core.utils.Translator;

public class MutationsTab extends DatabaseTab<IIndividual> {

    public MutationsTab(Supplier<ItemStack> stackSupplier) {
        super("mutations", stackSupplier);
    }

    @Override
    public void createElements(
            IDatabaseElement container,
            IIndividual individual,
            ItemStack itemStack) {

        IGenome genome = individual.getGenome();
        ISpeciesRoot speciesRoot = genome.getSpeciesRoot();
        IAlleleSpecies species = genome.getPrimary();

        Player player = Minecraft.getInstance().player;

        if (player == null) {
            return;
        }

        IBreedingTracker breedingTracker = speciesRoot.getBreedingTracker(
                player.level(),
                player.getGameProfile()
        );

        IElementLayoutHelper groupHelper = container.layoutHelper(
                (x, y) -> GuiElementFactory.INSTANCE
                        .createHorizontal(x + 1, y, 16),
                100,
                0
        );

        Collection<? extends IMutation> mutations =
                getValidMutations(speciesRoot.getCombinations(species));

        if (!mutations.isEmpty()) {
            container.label(
                    Translator.translateToLocal(
                            "for.gui.database.mutations.further"),
                    GuiElementAlignment.TOP_CENTER,
                    GuiConstants.UNDERLINED_STYLE
            );

            mutations.forEach(mutation ->
                    groupHelper.add(
                            GuiElementFactory.INSTANCE.createMutation(
                                    0, 0, 50, 16,
                                    mutation,
                                    species,
                                    breedingTracker
                            )
                    )
            );

            groupHelper.finish(true);
        }

        mutations = getValidMutations(
                speciesRoot.getResultantMutations(species)
        );

        if (mutations.isEmpty()) {
            return;
        }

        container.label(
                Translator.translateToLocal(
                        "for.gui.database.mutations.resultant"),
                GuiElementAlignment.TOP_CENTER,
                GuiConstants.UNDERLINED_STYLE
        );

        mutations.forEach(mutation ->
                groupHelper.add(
                        GuiElementFactory.INSTANCE.createMutationResultant(
                                0, 0, 50, 16,
                                mutation,
                                breedingTracker
                        )
                )
        );

        groupHelper.finish(true);
    }

    private Collection<? extends IMutation> getValidMutations(
            List<? extends IMutation> mutations) {

        List<IMutation> validMutations = new ArrayList<>(mutations);
        validMutations.removeIf(IMutation::isSecret);

        return validMutations;
    }
}
