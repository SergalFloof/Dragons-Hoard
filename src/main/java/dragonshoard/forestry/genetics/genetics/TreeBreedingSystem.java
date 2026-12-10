
package dragonshoard.forestry.genetics.genetics;

import com.mojang.authlib.GameProfile;

import dragonshoard.forestry.api.arboriculture.EnumGermlingType;
import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.IAlleleFruit;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.IArboristTracker;
import dragonshoard.forestry.api.arboriculture.IFruitProvider;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.arboriculture.ITreeMutation;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.core.genetics.IFieldKitPlugin;
import dragonshoard.forestry.api.core.gui.IPoint;
import dragonshoard.forestry.api.core.gui.ITexture;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IAlleleInteger;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IBreedingTracker;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.IFruitFamily;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.IMutation;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.api.genetics.ISpeciesType;
import dragonshoard.forestry.api.genetics.ITreeBreedingSystem;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.genetics.BreedingSystem;
import dragonshoard.forestry.core.genetics.ForestryAllele;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.resource.textures.StandardTexture;
import dragonshoard.forestry.core.texture.ForestryCoreTexture;
import dragonshoard.forestry.core.render.ForestryResourceManager;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.core.utils.datastructures.UniqueItemStackSet;
import dragonshoard.forestry.genetics.Genetics;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class TreeBreedingSystem extends BreedingSystem implements ITreeBreedingSystem {

    private final UniqueItemStackSet allFruits;
    private final UniqueItemStackSet allWoods;
    private final UniqueItemStackSet discoveredPlanks;
    private final UniqueItemStackSet discoveredFruits;
    private final UniqueItemStackSet discoveredWoods;

    public TreeBreedingSystem() {
        this.allFruits = new UniqueItemStackSet();
        this.allWoods = new UniqueItemStackSet();
        this.discoveredFruits = new UniqueItemStackSet();
        this.discoveredWoods = new UniqueItemStackSet();
        this.discoveredPlanks = new UniqueItemStackSet();

        this.iconUndiscovered = ForestryResourceManager.getInstance()
                .getItemSprite(Constants.GENETICS_MOD_ID, "icon/undiscovered_tree");
        this.iconDiscovered = ForestryResourceManager.getInstance()
                .getItemSprite(Constants.GENETICS_MOD_ID, "icon/discovered_tree");
    }

    @Override
    public float getChance(
            IMutation mutation,
            Player player,
            IAlleleSpecies firstSpecies,
            IAlleleSpecies secondSpecies
    ) {
        ISpeciesRoot speciesRoot = getSpeciesRoot();

        ITreeGenome genome0 = (ITreeGenome) speciesRoot.templateAsGenome(
                speciesRoot.getTemplate(firstSpecies)
        );
        ITreeGenome genome1 = (ITreeGenome) speciesRoot.templateAsGenome(
                speciesRoot.getTemplate(secondSpecies)
        );

        return ((ITreeMutation) mutation).getChance(
                player.level(),
                player.blockPosition(),
                (IAlleleTreeSpecies) firstSpecies,
                (IAlleleTreeSpecies) secondSpecies,
                genome0,
                genome1
        );
    }

    @Override
    public ISpeciesRoot getSpeciesRoot() {
        return TreeManager.treeRoot;
    }

    @Override
    public int getColour() {
        return 53006;
    }

    @Override
    public Class<? extends IBreedingTracker> getTrackerClass() {
        return IArboristTracker.class;
    }

    @Override
    public String getAlleleName(IChromosomeType chromosome, IAllele allele) {
        if (chromosome == EnumTreeChromosome.GIRTH) {
            IAlleleInteger alleleInteger = (IAlleleInteger) allele;
            return alleleInteger.getValue() + "x" + alleleInteger.getValue();
        }

        if (chromosome == EnumTreeChromosome.FRUITS
                && allele.getUID().contains(".")) {
            IFruitProvider provider = ((IAlleleFruit) allele).getProvider();

            return provider.getProducts().isEmpty()
                    ? Translator.translateToLocal("dragonshoard.forestry.allele.none")
                    : provider.getProducts().keySet().iterator().next()
                            .getHoverName().getString();
        }

        return super.getAlleleName(chromosome, allele);
    }

    @Override
    public void onSyncBreedingTracker(IBreedingTracker tracker) {
        this.discoveredFruits.clear();
        this.discoveredWoods.clear();

        for (IAlleleSpecies species : getDiscoveredSpecies(tracker)) {
            IAlleleTreeSpecies treeSpecies = (IAlleleTreeSpecies) species;
            ITreeGenome genome = (ITreeGenome) getSpeciesRoot().templateAsGenome(
                    getSpeciesRoot().getTemplate(treeSpecies)
            );

            IAlleleTreeSpecies primarySpecies = genome.getPrimary();
            ItemStack wood = primarySpecies.getWoodProvider().getWoodStack();

            if (!wood.isEmpty()) {
                this.discoveredWoods.add(wood);
            }

            this.discoveredFruits.addAll(
                    genome.getFruitProvider().getProducts().keySet()
            );
        }
    }

    @Override
    public final void calculateArrays() {
        super.calculateArrays();

        for (IAlleleSpecies species : this.allActiveSpecies) {
            IAlleleTreeSpecies treeSpecies = (IAlleleTreeSpecies) species;
            ITreeGenome genome = (ITreeGenome) getSpeciesRoot().templateAsGenome(
                    getSpeciesRoot().getTemplate(treeSpecies)
            );

            IAlleleTreeSpecies primarySpecies = genome.getPrimary();
            ItemStack wood = primarySpecies.getWoodProvider().getWoodStack();

            if (!wood.isEmpty()) {
                this.allWoods.add(wood);
            }

            this.allFruits.addAll(
                    genome.getFruitProvider().getProducts().keySet()
            );
        }
    }

    @Override
    public Collection<IAlleleSpecies> getTreesThatBearFruit(
            ItemStack fruit,
            boolean master,
            Level level,
            GameProfile player
    ) {
        Collection<IAlleleSpecies> speciesSet = master
                ? getAllSpecies()
                : getDiscoveredSpecies(level, player);

        List<IAlleleSpecies> found = new ArrayList<>();

        for (IAlleleSpecies species : speciesSet) {
            IAlleleTreeSpecies treeSpecies = (IAlleleTreeSpecies) species;
            ITreeGenome genome = (ITreeGenome) getSpeciesRoot().templateAsGenome(
                    getSpeciesRoot().getTemplate(treeSpecies)
            );

            for (ItemStack fruitStack : genome.getFruitProvider().getProducts().keySet()) {
                if (ItemStack.isSameItem(fruitStack, fruit)) {
                    found.add(species);
                }
            }
        }

        return found;
    }

    @Override
    public Collection<IAlleleSpecies> getTreesThatCanBearFruit(
            ItemStack fruit,
            boolean master,
            Level level,
            GameProfile player
    ) {
        Collection<IAlleleSpecies> speciesSet = master
                ? getAllSpecies()
                : getDiscoveredSpecies(level, player);

        List<IAlleleSpecies> found = new ArrayList<>();
        Set<IFruitFamily> providers = new HashSet<>();

        for (IAlleleSpecies species : speciesSet) {
            IAlleleTreeSpecies treeSpecies = (IAlleleTreeSpecies) species;
            ITreeGenome genome = (ITreeGenome) getSpeciesRoot().templateAsGenome(
                    getSpeciesRoot().getTemplate(treeSpecies)
            );

            for (ItemStack fruitStack : genome.getFruitProvider().getProducts().keySet()) {
                if (ItemStack.isSameItem(fruitStack, fruit)) {
                    providers.add(genome.getFruitProvider().getFamily());
                }
            }
        }

        for (IAlleleSpecies species : speciesSet) {
            IAlleleTreeSpecies treeSpecies = (IAlleleTreeSpecies) species;

            for (IFruitFamily family : providers) {
                if (treeSpecies.getSuitableFruit().contains(family)) {
                    found.add(species);
                    break;
                }
            }
        }

        return found;
    }

    @Override
    public Collection<IAlleleSpecies> getTreesThatHaveWood(
            ItemStack wood,
            boolean master,
            Level level,
            GameProfile player
    ) {
        Collection<IAlleleSpecies> speciesSet = master
                ? getAllSpecies()
                : getDiscoveredSpecies(level, player);

        List<IAlleleSpecies> found = new ArrayList<>();

        for (IAlleleSpecies species : speciesSet) {
            IAlleleTreeSpecies treeSpecies = (IAlleleTreeSpecies) species;
            ITreeGenome genome = TreeManager.treeRoot.templateAsGenome(
                    TreeManager.treeRoot.getTemplate(treeSpecies)
            );

            IAlleleTreeSpecies primarySpecies = genome.getPrimary();
            ItemStack woodStack = primarySpecies.getWoodProvider().getWoodStack();

            if (ItemStack.isSameItem(woodStack, wood)) {
                found.add(species);
            }
        }

        return found;
    }

    @Override
    public boolean isDNAManipulable(ItemStack member) {
        ISpeciesType type = getSpeciesRoot().getType(member);
        return isDNAManipulable(type);
    }

    @Override
    public boolean isDNAManipulable(@Nullable ISpeciesType type) {
        return type == EnumGermlingType.POLLEN;
    }

    @Override
    @Nullable
    public IIndividual getConversion(ItemStack stack) {
        return TreeManager.treeRoot.getMember(stack);
    }

    @Override
    public ISpeciesType[] getActiveTypes() {
        return new ISpeciesType[]{
                EnumGermlingType.SAPLING,
                EnumGermlingType.POLLEN
        };
    }

    @Override
    public void addExtraAlleles(
            IChromosomeType chromosome,
            TreeSet<IAllele> alleles
    ) {
        switch ((EnumTreeChromosome) chromosome) {
            case FERTILITY:
                for (ForestryAllele.Saplings allele : ForestryAllele.Saplings.values()) {
                    alleles.add(allele.getAllele());
                }
                break;

            case GIRTH:
                for (ForestryAllele.Int allele : ForestryAllele.Int.values()) {
                    alleles.add(allele.getAllele());
                }
                break;

            case HEIGHT:
                for (ForestryAllele.TreeHeight allele : ForestryAllele.TreeHeight.values()) {
                    alleles.add(allele.getAllele());
                }
                break;

            case MATURATION:
                for (ForestryAllele.Maturation allele : ForestryAllele.Maturation.values()) {
                    alleles.add(allele.getAllele());
                }
                break;

            case SAPPINESS:
                for (ForestryAllele.Sappiness allele : ForestryAllele.Sappiness.values()) {
                    alleles.add(allele.getAllele());
                }
                break;

            case YIELD:
                for (ForestryAllele.Yield allele : ForestryAllele.Yield.values()) {
                    alleles.add(allele.getAllele());
                }
                break;

            case FIREPROOF:
                for (ForestryAllele.Bool allele : ForestryAllele.Bool.values()) {
                    alleles.add(allele.getAllele());
                }
                break;
        }
    }

    @Override
    public IFieldKitPlugin getFieldKitPlugin() {
        return new FieldKitPlugin();
    }

    @Override
    public Set<ItemStack> getAllFruits() {
        return allFruits;
    }

    @Override
    public Set<ItemStack> getAllWoods() {
        return allWoods;
    }

    private static class FieldKitPlugin implements IFieldKitPlugin {

        @Override
        public Map<IChromosomeType, IPoint> getChromosomePickerPositions() {
            Map<IChromosomeType, IPoint> positions = new HashMap<>();

            positions.put(EnumTreeChromosome.SPECIES, new Point(48, 48));
            positions.put(EnumTreeChromosome.HEIGHT, new Point(43, 84));
            positions.put(EnumTreeChromosome.FERTILITY, new Point(25, 63));
            positions.put(EnumTreeChromosome.FRUITS, new Point(72, 57));
            positions.put(EnumTreeChromosome.YIELD, new Point(21, 43));
            positions.put(EnumTreeChromosome.SAPPINESS, new Point(15, 17));
            positions.put(EnumTreeChromosome.EFFECT, new Point(67, 15));
            positions.put(EnumTreeChromosome.MATURATION, new Point(70, 34));
            positions.put(EnumTreeChromosome.GIRTH, new Point(45, 67));
            positions.put(EnumTreeChromosome.FIREPROOF, new Point(5, 70));

            return positions;
        }

        @Override
        public ITexture getTypeTexture() {
            return new StandardTexture(
                    96,
                    0,
                    96,
                    96,
                    ForestryCoreTexture.GUI_BREEDING
            );
        }
    }
}
