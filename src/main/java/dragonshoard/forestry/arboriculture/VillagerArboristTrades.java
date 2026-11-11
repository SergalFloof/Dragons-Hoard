package dragonshoard.forestry.arboriculture;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;

import dragonshoard.forestry.api.arboriculture.EnumForestryWoodType;
import dragonshoard.forestry.api.arboriculture.EnumGermlingType;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.IIndividual;

public class VillagerArboristTrades {

    public static class GiveLogsForEmeralds implements VillagerTrades.ItemListing {

        @Nullable
        public final IntProvider emeraldPriceInfo;

        @Nullable
        public final IntProvider sellInfo;

        public GiveLogsForEmeralds(
                @Nullable IntProvider emeraldPriceInfo,
                @Nullable IntProvider sellInfo
        ) {
            this.emeraldPriceInfo = emeraldPriceInfo;
            this.sellInfo = sellInfo;
        }

        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            int sellCount = sellInfo != null
                    ? sellInfo.sample(random)
                    : 1;

            int emeraldCount = emeraldPriceInfo != null
                    ? emeraldPriceInfo.sample(random)
                    : 1;

            EnumForestryWoodType woodType =
            		EnumForestryWoodType.getRandom(
            		        new java.util.Random(random.nextLong())
            		);

            ItemStack sellStack = TreeManager.woodAccess.getStack(
                    woodType,
                    WoodBlockKind.LOG,
                    false
            );

            sellStack.setCount(sellCount);

            ItemStack emeralds = new ItemStack(
                    Items.EMERALD,
                    emeraldCount
            );

            return new MerchantOffer(
                    emeralds,
                    sellStack,
                    12,
                    0,
                    0.05F
            );
        }
    }

    public static class GivePlanksForEmeralds implements VillagerTrades.ItemListing {

        @Nullable
        public final IntProvider emeraldPriceInfo;

        @Nullable
        public final IntProvider sellInfo;

        public GivePlanksForEmeralds(
                @Nullable IntProvider emeraldPriceInfo,
                @Nullable IntProvider sellInfo
        ) {
            this.emeraldPriceInfo = emeraldPriceInfo;
            this.sellInfo = sellInfo;
        }

        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            int sellCount = sellInfo != null
                    ? sellInfo.sample(random)
                    : 1;

            int emeraldCount = emeraldPriceInfo != null
                    ? emeraldPriceInfo.sample(random)
                    : 1;

            EnumForestryWoodType woodType =
            		EnumForestryWoodType.getRandom(
            		        new java.util.Random(random.nextLong())
            		);

            ItemStack sellStack = TreeManager.woodAccess.getStack(
                    woodType,
                    WoodBlockKind.PLANKS,
                    false
            );

            sellStack.setCount(sellCount);

            ItemStack emeralds = new ItemStack(
                    Items.EMERALD,
                    emeraldCount
            );

            return new MerchantOffer(
                    emeralds,
                    sellStack,
                    12,
                    0,
                    0.05F
            );
        }
    }

    public static class GivePollenForEmeralds implements VillagerTrades.ItemListing {

        @Nullable
        public final IntProvider emeraldPriceInfo;

        @Nullable
        public final IntProvider sellInfo;

        private final EnumGermlingType type;

        private final int maxComplexity;

        public GivePollenForEmeralds(
                @Nullable IntProvider emeraldPriceInfo,
                @Nullable IntProvider sellInfo,
                EnumGermlingType type,
                int maxComplexity
        ) {
            this.emeraldPriceInfo = emeraldPriceInfo;
            this.sellInfo = sellInfo;
            this.type = type;
            this.maxComplexity = maxComplexity;
        }

        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            int sellCount = sellInfo != null
                    ? sellInfo.sample(random)
                    : 1;

            int emeraldCount = emeraldPriceInfo != null
                    ? emeraldPriceInfo.sample(random)
                    : 1;

            IChromosomeType treeSpeciesType =
                    TreeManager.treeRoot.getSpeciesChromosomeType();

            Collection<IAllele> registeredSpecies =
                    AlleleManager.alleleRegistry.getRegisteredAlleles(
                            treeSpeciesType
                    );

            List<IAlleleSpecies> potentialSpecies = new ArrayList<>();

            for (IAllele allele : registeredSpecies) {
                if (allele instanceof IAlleleSpecies species
                        && species.getComplexity() <= maxComplexity) {
                    potentialSpecies.add(species);
                }
            }

            if (potentialSpecies.isEmpty()) {
                return null;
            }

            IAlleleSpecies chosenSpecies = potentialSpecies.get(
                    random.nextInt(potentialSpecies.size())
            );

            IAllele[] template = TreeManager.treeRoot.getTemplate(chosenSpecies);

            IIndividual individual =
                    TreeManager.treeRoot.templateAsIndividual(template);

            ItemStack sellStack = TreeManager.treeRoot.getMemberStack(
                    individual,
                    type
            );

            sellStack.setCount(sellCount);

            ItemStack emeralds = new ItemStack(
                    Items.EMERALD,
                    emeraldCount
            );

            return new MerchantOffer(
                    emeralds,
                    sellStack,
                    12,
                    0,
                    0.05F
            );
        }
    }
}