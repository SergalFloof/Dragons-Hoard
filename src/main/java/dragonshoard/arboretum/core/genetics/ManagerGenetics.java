
package dragonshoard.arboretum.core.genetics;


import com.google.common.base.Preconditions;
import com.google.common.collect.Iterables;
import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.api.core.genetics.IItemAnalysable;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleFloat;
import dragonshoard.arboretum.api.genetics.IAlleleInteger;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

public class ManagerGenetics extends ForestryManagerBase {

    private final Map<ISpeciesRoot, IBreedingSystem> BREEDING_SYSTEMS;
    private final List<IChromosomeType> invalidChromosomeTypes;
    private final Map<ISpeciesRoot, Map<IChromosomeType, List<IAllele>>> chromosomeArray;

    public ManagerGenetics() {
        this.BREEDING_SYSTEMS = new LinkedHashMap<>();
        this.invalidChromosomeTypes = new ArrayList<>();
        this.chromosomeArray = new LinkedHashMap<>();
    }

    public static boolean isAnalysable(final ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        final IIndividual individual =
                AlleleManager.alleleRegistry.getIndividual(stack);

        final ManagerGenetics genetics =
                ForestryManagerBase.getManager(ManagerGenetics.class);

        return individual != null
                || stack.getItem() instanceof IItemAnalysable
                || genetics.getConversion(stack) != null;
    }

    public static boolean isAnalysed(final ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        final IIndividual individual =
                AlleleManager.alleleRegistry.getIndividual(stack);

        if (individual != null) {
            return individual.isAnalyzed();
        }

        return stack.getItem() instanceof IItemAnalysable analysable
                && analysable.isAnalysed(stack);
    }

    public static ItemStack analyse(
            ItemStack stack,
            final Level world,
            final GameProfile username
    ) {
        if (!stack.isEmpty()) {
            final ManagerGenetics genetics =
                    ForestryManagerBase.getManager(ManagerGenetics.class);

            ItemStack conversion =
                    genetics.getConversionStack(stack).copy();

            if (!conversion.isEmpty()) {
                conversion.setCount(stack.getCount());
                stack = conversion;
            }

            ISpeciesRoot root =
                    AlleleManager.alleleRegistry.getSpeciesRoot(stack);

            if (root != null) {
                final IIndividual individual = root.getMember(stack);
                individual.analyze();

                IBreedingTracker breedingTracker =
                        individual.getGenome().getSpeciesRoot()
                                .getBreedingTracker(world, username);

                breedingTracker.registerBirth(individual);

                final CompoundTag tag = new CompoundTag();
                individual.writeToNBT(tag);
                stack.setTag(tag);

                return stack;
            }

            if (stack.getItem() instanceof IItemAnalysable analysable) {
                return analysable.analyse(stack);
            }
        }

        return stack;
    }

    @Override
    public void postInit() {
        this.refreshData();
    }

    @Nullable
    public IBreedingSystem getSystem(final String string) {
        for (final IBreedingSystem system : this.BREEDING_SYSTEMS.values()) {
            if (system.getIdent().equals(string)) {
                return system;
            }
        }

        return null;
    }

    public IBreedingSystem getSystem(final ISpeciesRoot root) {
        String rootUID = root.getUID();
        IBreedingSystem system = this.getSystem(rootUID);

        Preconditions.checkState(
                system != null,
                "Could not find system for species root %s",
                rootUID
        );

        return system;
    }

    public ISpeciesRoot getSpeciesRoot(final IAlleleSpecies species) {
        return species.getRoot();
    }

    public int[] getTolerance(
            final dragonshoard.arboretum.api.genetics.EnumTolerance tolerance
    ) {
        return Tolerance.values()[tolerance.ordinal()].getBounds();
    }

    public Collection<IBreedingSystem> getActiveSystems() {
        return this.BREEDING_SYSTEMS.values();
    }

    public IBreedingSystem getFirstActiveSystem() {
        Collection<IBreedingSystem> activeSystems = getActiveSystems();
        IBreedingSystem first = Iterables.getFirst(activeSystems, null);

        if (first == null) {
            throw new IllegalStateException("There are no breeding systems");
        }

        return first;
    }

    public void registerBreedingSystem(final IBreedingSystem system) {
        this.BREEDING_SYSTEMS.put(system.getSpeciesRoot(), system);
    }

    @Nullable
    public IBreedingSystem getConversionSystem(final ItemStack stack) {
        if (!stack.isEmpty()) {
            for (final IBreedingSystem system : this.getActiveSystems()) {
                if (system.getConversion(stack) != null) {
                    return system;
                }
            }
        }

        return null;
    }

    public ItemStack getConversionStack(final ItemStack stack) {
        if (!stack.isEmpty()) {
            final IBreedingSystem system = this.getConversionSystem(stack);

            if (system != null) {
                return system.getConversionStack(stack);
            }
        }

        return ItemStack.EMPTY;
    }

    @Nullable
    public IIndividual getConversion(final ItemStack stack) {
        final IBreedingSystem system = this.getConversionSystem(stack);

        return system == null ? null : system.getConversion(stack);
    }

    @SubscribeEvent
    public void onWorldLoad(final LevelEvent.Load event) {
        this.refreshData();
    }

    private void refreshData() {
        this.loadAlleles();

        for (IBreedingSystem system : this.getActiveSystems()) {
            system.calculateArrays();
        }
    }

    private void loadAlleles() {
        this.invalidChromosomeTypes.clear();

        for (IBreedingSystem system : BREEDING_SYSTEMS.values()) {
            ISpeciesRoot root = system.getSpeciesRoot();

            Map<IChromosomeType, List<IAllele>> chromosomeMap =
                    new LinkedHashMap<>();

            for (IChromosomeType chromosome : root.getKaryotype()) {
                TreeSet<IAllele> alleles =
                        new TreeSet<>(new ComparatorAllele());

                for (IIndividual individual : root.getIndividualTemplates()) {
                    IGenome genome = individual.getGenome();

                    IAllele activeAllele = genome.getActiveAllele(chromosome);
                    IAllele inactiveAllele = genome.getInactiveAllele(chromosome);

                    if (chromosome.getAlleleClass().isInstance(activeAllele)) {
                        alleles.add(activeAllele);
                    }

                    if (chromosome.getAlleleClass().isInstance(inactiveAllele)) {
                        alleles.add(inactiveAllele);
                    }
                }

                system.addExtraAlleles(chromosome, alleles);

                if (alleles.isEmpty()) {
                    this.invalidChromosomeTypes.add(chromosome);
                } else {
                    final List<IAllele> alleleList = new ArrayList<>(alleles);
                    chromosomeMap.put(chromosome, alleleList);
                }
            }

            this.chromosomeArray.put(root, chromosomeMap);
        }
    }

    public Map<IChromosomeType, List<IAllele>> getChromosomeMap(
            final ISpeciesRoot root
    ) {
        return this.chromosomeArray.get(root);
    }

    public Collection<IChromosomeType> getActiveChromosomes(
            final ISpeciesRoot root
    ) {
        return this.getChromosomeMap(root).keySet();
    }

    public boolean isInvalidChromosome(final IChromosomeType type) {
        return this.invalidChromosomeTypes.contains(type);
    }

    static class ComparatorAllele implements Comparator<IAllele> {

        @Override
        public int compare(final IAllele o1, final IAllele o2) {
            if (o1 == null || o2 == null) {
                throw new NullPointerException("Allele is null!");
            }

            if (o1 instanceof IAlleleFloat allele1
                    && o2 instanceof IAlleleFloat allele2) {
                return Float.compare(allele1.getValue(), allele2.getValue());
            }

            if (o1 instanceof IAlleleInteger allele1
                    && o2 instanceof IAlleleInteger allele2) {
                return Integer.compare(allele1.getValue(), allele2.getValue());
            }

            if (o1.getAlleleName() != null && o2.getAlleleName() != null) {
                return o1.getAlleleName().compareTo(o2.getAlleleName());
            }

            return o1.getUID().compareTo(o2.getUID());
        }
    }
}
