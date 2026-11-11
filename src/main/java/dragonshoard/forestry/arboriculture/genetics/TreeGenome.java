
package dragonshoard.forestry.arboriculture.genetics;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.IAlleleFruit;
import dragonshoard.forestry.api.arboriculture.IAlleleLeafEffect;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.IFruitProvider;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IAlleleBoolean;
import dragonshoard.forestry.api.genetics.IAlleleFloat;
import dragonshoard.forestry.api.genetics.IAlleleInteger;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IChromosome;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.genetics.Genome;

public class TreeGenome extends Genome implements ITreeGenome {

    @Nullable
    private Boolean matchesTemplateCached;

    public TreeGenome(IChromosome[] chromosomes) {
        super(chromosomes);
    }

    public TreeGenome(CompoundTag tag) {
        super(tag);
    }

    // NBT RETRIEVAL

    public static IAlleleTreeSpecies getSpecies(ItemStack itemStack) {
        Preconditions.checkArgument(
                TreeManager.treeRoot.isMember(itemStack),
                "ItemStack must be a tree"
        );

        IAlleleSpecies species = getSpeciesDirectly(
                TreeManager.treeRoot,
                itemStack
        );

        if (species instanceof IAlleleTreeSpecies treeSpecies) {
            return treeSpecies;
        }

        return (IAlleleTreeSpecies) getActiveAllele(
                itemStack,
                EnumTreeChromosome.SPECIES,
                TreeManager.treeRoot
        );
    }

    // SPECIES

    @Override
    public IAlleleTreeSpecies getPrimary() {
        return (IAlleleTreeSpecies) getActiveAllele(
                EnumTreeChromosome.SPECIES
        );
    }

    @Override
    public IAlleleTreeSpecies getSecondary() {
        return (IAlleleTreeSpecies) getInactiveAllele(
                EnumTreeChromosome.SPECIES
        );
    }

    // FRUIT

    @Override
    public IFruitProvider getFruitProvider() {
        return ((IAlleleFruit) getActiveAllele(
                EnumTreeChromosome.FRUITS
        )).getProvider();
    }

    // GROWTH

    @Override
    public float getHeight() {
        return ((IAlleleFloat) getActiveAllele(
                EnumTreeChromosome.HEIGHT
        )).getValue();
    }

    @Override
    public float getFertility() {
        return ((IAlleleFloat) getActiveAllele(
                EnumTreeChromosome.FERTILITY
        )).getValue();
    }

    @Override
    public float getYield() {
        return ((IAlleleFloat) getActiveAllele(
                EnumTreeChromosome.YIELD
        )).getValue();
    }

    @Override
    public float getSappiness() {
        return ((IAlleleFloat) getActiveAllele(
                EnumTreeChromosome.SAPPINESS
        )).getValue();
    }

    @Override
    public int getMaturationTime() {
        return ((IAlleleInteger) getActiveAllele(
                EnumTreeChromosome.MATURATION
        )).getValue();
    }

    @Override
    public int getGirth() {
        return ((IAlleleInteger) getActiveAllele(
                EnumTreeChromosome.GIRTH
        )).getValue();
    }

    @Override
    public boolean getFireproof() {
        return ((IAlleleBoolean) getActiveAllele(
                EnumTreeChromosome.FIREPROOF
        )).getValue();
    }

    // EFFECTS

    @Override
    public IAlleleLeafEffect getEffect() {
        return (IAlleleLeafEffect) getActiveAllele(
                EnumTreeChromosome.EFFECT
        );
    }

    // ITEMS

    @Override
    public ItemStack getDecorativeLeaves() {
        return getPrimary()
                .getLeafProvider()
                .getDecorativeLeaves();
    }

    // SPECIES ROOT

    @Override
    public ISpeciesRoot getSpeciesRoot() {
        return TreeManager.treeRoot;
    }

    // TEMPLATE MATCHING

    @Override
    public boolean matchesTemplateGenome() {
        if (matchesTemplateCached == null) {
            matchesTemplateCached = calculateMatchesTemplateGenome();
        }

        return matchesTemplateCached;
    }

    private boolean calculateMatchesTemplateGenome() {
        IAlleleTreeSpecies primary = getPrimary();
        IAllele[] template = getSpeciesRoot().getTemplate(primary);
        IChromosome[] chromosomes = getChromosomes();

        for (int i = 0; i < chromosomes.length; i++) {
            IChromosome chromosome = chromosomes[i];
            String templateUid = template[i].getUID();

            IAllele primaryAllele = chromosome.getPrimaryAllele();
            if (!primaryAllele.getUID().equals(templateUid)) {
                return false;
            }

            IAllele secondaryAllele = chromosome.getSecondaryAllele();
            if (!secondaryAllele.getUID().equals(templateUid)) {
                return false;
            }
        }

        return true;
    }
}
