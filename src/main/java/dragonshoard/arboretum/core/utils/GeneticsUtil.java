package dragonshoard.arboretum.core.utils;

import java.util.HashSet;
import java.util.Set;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.arboriculture.ArboricultureCapabilities;
import dragonshoard.arboretum.api.arboriculture.EnumGermlingType;
import dragonshoard.arboretum.api.arboriculture.ITree;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.core.IArmorNaturalist;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.ICheckPollinatable;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.IMutation;
import dragonshoard.arboretum.api.genetics.IPollinatable;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.genetics.ISpeciesRootPollinatable;
import dragonshoard.arboretum.api.lepidopterology.IButterfly;
import dragonshoard.arboretum.api.lepidopterology.IButterflyNursery;
import dragonshoard.arboretum.core.genetics.ItemGE;
import dragonshoard.arboretum.core.tiles.TileUtil;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class GeneticsUtil {

    public static boolean hasNaturalistEye(Player player) {
        ItemStack armorItemStack = player.getItemBySlot(EquipmentSlot.HEAD);

        if (armorItemStack.isEmpty()) {
            return false;
        }

        Item armorItem = armorItemStack.getItem();
        IArmorNaturalist armorNaturalist = null;

        if (armorItem instanceof IArmorNaturalist naturalistArmor) {
            // Legacy armor implementation.
            armorNaturalist = naturalistArmor;
        } else if (armorItemStack.getCapability(
                ArboricultureCapabilities.ARMOR_NATURALIST
        ).isPresent()) {
            armorNaturalist = armorItemStack.getCapability(
                    ArboricultureCapabilities.ARMOR_NATURALIST
            ).orElse(null);
        }

        return armorNaturalist != null
                && armorNaturalist.canSeePollination(
                        player, armorItemStack, true
                );
    }

    public static boolean canNurse(IButterfly butterfly, Level level, BlockPos pos) {
        IButterflyNursery nursery =
        		CoreBlockEntityUtil.getTile(level, pos, IButterflyNursery.class);

        return nursery != null && nursery.canNurse(butterfly);
    }

    /**
     * Returns an ICheckPollinatable that can be checked but not mated.
     * Used to check for pollination traits without altering the world by
     * changing vanilla leaves to Forestry ones.
     */
    @Nullable
    public static ICheckPollinatable getCheckPollinatable(
            Level level, BlockPos pos
    ) {
        IPollinatable pollinatable =
        		CoreBlockEntityUtil.getTile(level, pos, IPollinatable.class);

        if (pollinatable != null) {
            return pollinatable;
        }

        IIndividual pollen = getPollen(level, pos);

        if (pollen != null) {
            ISpeciesRoot root = pollen.getGenome().getSpeciesRoot();

            if (root instanceof ISpeciesRootPollinatable pollinatableRoot) {
                return pollinatableRoot.createPollinatable(pollen);
            }
        }

        return null;
    }

    /**
     * Returns an IPollinatable that can be mated.
     * This may convert vanilla leaves to Forestry leaves.
     */
    @Nullable
    public static IPollinatable getOrCreatePollinatable(
            @Nullable GameProfile owner,
            Level level,
            BlockPos pos,
            boolean convertVanilla
    ) {
        IPollinatable pollinatable =
        		CoreBlockEntityUtil.getTile(level, pos, IPollinatable.class);

        if (pollinatable == null && convertVanilla) {
            IIndividual pollen = getPollen(level, pos);

            if (pollen != null) {
                ISpeciesRoot root = pollen.getGenome().getSpeciesRoot();

                if (root instanceof ISpeciesRootPollinatable pollinatableRoot) {
                    pollinatable = pollinatableRoot.tryConvertToPollinatable(
                            owner, level, pos, pollen
                    );
                }
            }
        }

        return pollinatable;
    }

    @Nullable
    public static IButterflyNursery getOrCreateNursery(
            @Nullable GameProfile gameProfile,
            Level level,
            BlockPos pos,
            boolean convertVanilla
    ) {
        IButterflyNursery nursery = getNursery(level, pos);

        if (nursery == null && convertVanilla) {
            IIndividual pollen = getPollen(level, pos);

            if (pollen instanceof ITree tree) {
                if (tree.setLeaves(level, gameProfile, pos)) {
                    nursery = getNursery(level, pos);
                }
            }
        }

        return nursery;
    }

    public static boolean canCreateNursery(Level level, BlockPos pos) {
        IIndividual pollen = getPollen(level, pos);
        return pollen instanceof ITree;
    }

    @Nullable
    public static IButterflyNursery getNursery(Level level, BlockPos pos) {
        return CoreBlockEntityUtil.getTile(level, pos, IButterflyNursery.class);
    }

    /**
     * Gets pollen from a location without affecting the pollen source.
     */
    @Nullable
    public static IIndividual getPollen(Level level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) {
            return null;
        }

        ICheckPollinatable checkPollinatable =
        		CoreBlockEntityUtil.getTile(level, pos, ICheckPollinatable.class);

        if (checkPollinatable != null) {
            return checkPollinatable.getPollen();
        }

        BlockState blockState = level.getBlockState(pos);

        for (ISpeciesRoot root :
                AlleleManager.alleleRegistry.getSpeciesRoot().values()) {
            IIndividual individual = root.translateMember(blockState);

            if (individual != null) {
                return individual;
            }
        }

        return null;
    }

    @Nullable
    public static IIndividual getGeneticEquivalent(ItemStack itemStack) {
        Item item = itemStack.getItem();

        if (item instanceof ItemGE itemGE) {
            return itemGE.getIndividual(itemStack);
        }

        for (ISpeciesRoot root :
                AlleleManager.alleleRegistry.getSpeciesRoot().values()) {
            IIndividual individual = root.translateMember(itemStack);

            if (individual != null) {
                return individual;
            }
        }

        return null;
    }

    public static ItemStack convertToGeneticEquivalent(ItemStack foreign) {
        if (AlleleManager.alleleRegistry.getSpeciesRoot(foreign) == null) {
            IIndividual individual = getGeneticEquivalent(foreign);

            if (individual != null) {
                ItemStack equivalent = TreeManager.treeRoot.getMemberStack(
                        individual,
                        EnumGermlingType.SAPLING
                );

                equivalent.setCount(foreign.getCount());
                return equivalent;
            }
        }

        return foreign;
    }

    public static int getResearchComplexity(
            IAlleleSpecies species,
            IChromosomeType speciesChromosome
    ) {
        return 1 + getGeneticAdvancement(
                species, new HashSet<>(), speciesChromosome
        );
    }

    private static int getGeneticAdvancement(
            IAlleleSpecies species,
            Set<IAlleleSpecies> exclude,
            IChromosomeType speciesChromosome
    ) {
        int highest = 0;
        exclude.add(species);

        for (IMutation mutation :
                species.getRoot().getPaths(species, speciesChromosome)) {
            highest = getHighestAdvancement(
                    mutation.getAllele0(),
                    highest,
                    exclude,
                    speciesChromosome
            );

            highest = getHighestAdvancement(
                    mutation.getAllele1(),
                    highest,
                    exclude,
                    speciesChromosome
            );
        }

        return 1 + highest;
    }

    private static int getHighestAdvancement(
            IAlleleSpecies mutationSpecies,
            int highest,
            Set<IAlleleSpecies> exclude,
            IChromosomeType speciesChromosome
    ) {
        if (exclude.contains(mutationSpecies)
                || AlleleManager.alleleRegistry.isBlacklisted(
                        mutationSpecies.getUID())) {
            return highest;
        }

        int otherAdvance = getGeneticAdvancement(
                mutationSpecies, exclude, speciesChromosome
        );

        return otherAdvance > highest ? otherAdvance : highest;
    }
}