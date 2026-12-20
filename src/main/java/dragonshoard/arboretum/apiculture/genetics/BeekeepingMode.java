
package dragonshoard.arboretum.apiculture.genetics;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.DefaultBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBeekeepingMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class BeekeepingMode implements IBeekeepingMode {

    public static final IBeekeepingMode easy =
            new BeekeepingMode("EASY", 2.0F, 1.0F, 1.0F, false, false);

    public static final IBeekeepingMode normal =
            new BeekeepingMode("NORMAL", 1.0F, 1.0F, 1.0F, false, true);

    public static final IBeekeepingMode hard =
            new BeekeepingMode("HARD", 0.75F, 1.5F, 1.0F, false, true);

    public static final IBeekeepingMode hardcore =
            new BeekeepingMode("HARDCORE", 0.5F, 5.0F, 0.8F, true, true);

    public static final IBeekeepingMode insane =
            new BeekeepingMode("INSANE", 0.2F, 10.0F, 0.6F, true, true);

    private final RandomSource rand;
    private final String name;
    private final boolean reducesFertility;
    private final boolean canFatigue;
    private final IBeeModifier beeModifier;

    public BeekeepingMode(
            String name,
            float mutationModifier,
            float lifespanModifier,
            float speedModifier,
            boolean reducesFertility,
            boolean canFatigue
    ) {
        this.rand = RandomSource.create();
        this.name = name;
        this.reducesFertility = reducesFertility;
        this.canFatigue = canFatigue;
        this.beeModifier = new BeekeepingModeBeeModifier(
                mutationModifier,
                lifespanModifier,
                speedModifier
        );
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public List<String> getDescription() {
        List<String> descriptions = new ArrayList<>();
        descriptions.add("beemode." + name.toLowerCase(Locale.ENGLISH) + ".desc");
        return descriptions;
    }

    @Override
    public float getWearModifier() {
        return 1.0F;
    }

    @Override
    public int getFinalFertility(IBee queen, Level level, BlockPos pos) {
        int toCreate = queen.getGenome().getFertility();

        if (reducesFertility) {
            toCreate = level.getRandom().nextInt(toCreate);
        }

        return toCreate;
    }

    @Override
    public boolean isFatigued(IBee queen, IBeeHousing housing) {
        if (!canFatigue || queen.isNatural()) {
            return false;
        }

        IBeeModifier housingModifier =
                BeeManager.beeRoot.createBeeHousingModifier(housing);

        return queen.getGeneration() > 96 + rand.nextInt(6) + rand.nextInt(6)
                && rand.nextFloat() < 0.02F
                * housingModifier.getGeneticDecay(queen.getGenome(), 1.0F);
    }

    @Override
    public boolean isDegenerating(
            IBee queen,
            IBee offspring,
            IBeeHousing housing
    ) {
        IBeeModifier housingModifier =
                BeeManager.beeRoot.createBeeHousingModifier(housing);

        float mutationModifier = housingModifier.getMutationModifier(
                queen.getGenome(),
                queen.getMate(),
                1.0F
        );

        if (mutationModifier > 10.0F) {
            return housing.getWorldObj().getRandom().nextFloat() * 100
                    < 0.4 * (mutationModifier * mutationModifier - 100);
        }

        return false;
    }

    @Override
    public boolean isNaturalOffspring(IBee queen) {
        return queen.isNatural();
    }

    @Override
    public boolean mayMultiplyPrincess(IBee queen) {
        return true;
    }

    @Override
    public IBeeModifier getBeeModifier() {
        return beeModifier;
    }

    private static class BeekeepingModeBeeModifier extends DefaultBeeModifier {

        private final float mutationModifier;
        private final float lifespanModifier;
        private final float speedModifier;

        public BeekeepingModeBeeModifier(
                float mutationModifier,
                float lifespanModifier,
                float speedModifier
        ) {
            this.mutationModifier = mutationModifier;
            this.lifespanModifier = lifespanModifier;
            this.speedModifier = speedModifier;
        }

        @Override
        public float getMutationModifier(
                IBeeGenome genome,
                IBeeGenome mate,
                float currentModifier
        ) {
            return mutationModifier;
        }

        @Override
        public float getLifespanModifier(
                IBeeGenome genome,
                @Nullable IBeeGenome mate,
                float currentModifier
        ) {
            return lifespanModifier;
        }

        @Override
        public float getProductionModifier(
                IBeeGenome genome,
                float currentModifier
        ) {
            return Math.min(speedModifier, 16.0F);
        }
    }
}
