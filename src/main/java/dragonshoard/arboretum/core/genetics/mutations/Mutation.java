
package dragonshoard.arboretum.core.genetics.mutations;

import com.google.common.base.MoreObjects;

import dragonshoard.arboretum.api.climate.IClimateProvider;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IMutation;
import dragonshoard.arboretum.api.genetics.IMutationBuilder;
import dragonshoard.arboretum.api.genetics.IMutationCondition;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.biome.Biome;

public abstract class Mutation implements IMutation, IMutationBuilder {

    private final int chance;

    private final IAlleleSpecies species0;
    private final IAlleleSpecies species1;

    private final IAllele[] template;

    private final List<IMutationCondition> mutationConditions = new ArrayList<>();
    private final List<String> specialConditions = new ArrayList<>();

    private boolean isSecret = false;

    protected Mutation(
            IAlleleSpecies species0,
            IAlleleSpecies species1,
            IAllele[] template,
            int chance) {

        this.species0 = species0;
        this.species1 = species1;
        this.template = template;
        this.chance = chance;
    }

    @Override
    public Collection<String> getSpecialConditions() {
        return specialConditions;
    }

    @Override
    public Mutation setIsSecret() {
        isSecret = true;
        return this;
    }

    @Override
    public Mutation restrictTemperature(EnumTemperature temperature) {
        return restrictTemperature(temperature, temperature);
    }

    @Override
    public Mutation restrictTemperature(
            EnumTemperature minTemperature,
            EnumTemperature maxTemperature) {

        IMutationCondition mutationCondition =
                new MutationConditionTemperature(minTemperature, maxTemperature);

        return addMutationCondition(mutationCondition);
    }

    @Override
    public Mutation restrictHumidity(EnumHumidity humidity) {
        return restrictHumidity(humidity, humidity);
    }

    @Override
    public Mutation restrictHumidity(
            EnumHumidity minHumidity,
            EnumHumidity maxHumidity) {

        IMutationCondition mutationCondition =
                new MutationConditionHumidity(minHumidity, maxHumidity);

        return addMutationCondition(mutationCondition);
    }

    @SafeVarargs
    @Override
    public final Mutation restrictBiomeType(TagKey<Biome>... biomeTags) {
        IMutationCondition mutationCondition =
                new MutationConditionBiome(biomeTags);

        return addMutationCondition(mutationCondition);
    }

    @Override
    public Mutation requireDay() {
        IMutationCondition mutationCondition =
                new MutationConditionDaytime(true);

        return addMutationCondition(mutationCondition);
    }

    @Override
    public Mutation requireNight() {
        IMutationCondition mutationCondition =
                new MutationConditionDaytime(false);

        return addMutationCondition(mutationCondition);
    }

    @Override
    public Mutation restrictDateRange(
            int startMonth,
            int startDay,
            int endMonth,
            int endDay) {

        IMutationCondition mutationCondition =
                new MutationConditionTimeLimited(
                        startMonth,
                        startDay,
                        endMonth,
                        endDay
                );

        return addMutationCondition(mutationCondition);
    }

    @Override
    public Mutation requireResource(BlockState... acceptedBlockStates) {
        IMutationCondition mutationCondition =
                new MutationConditionRequiresResource(acceptedBlockStates);

        return addMutationCondition(mutationCondition);
    }

    /**
     * @deprecated Ore dictionary names are no longer supported by modern Minecraft.
     * Use a block tag-based resource requirement instead.
     */
    @Deprecated
    @Override
    public Mutation requireResource(String oreName) {
        IMutationCondition mutationCondition =
                new MutationConditionRequiresResource(oreName);

        return addMutationCondition(mutationCondition);
    }

    @Override
    public Mutation addMutationCondition(IMutationCondition mutationCondition) {
        mutationConditions.add(mutationCondition);
        specialConditions.add(mutationCondition.getDescription());
        return this;
    }

    protected float getChance(
            Level world,
            BlockPos pos,
            IAllele allele0,
            IAllele allele1,
            IGenome genome0,
            IGenome genome1,
            IClimateProvider climate) {

        float mutationChance = chance;

        for (IMutationCondition mutationCondition : mutationConditions) {
            mutationChance *= mutationCondition.getChance(
                    world,
                    pos,
                    allele0,
                    allele1,
                    genome0,
                    genome1,
                    climate
            );

            if (mutationChance == 0) {
                return 0;
            }
        }

        return mutationChance;
    }

    @Override
    public IAlleleSpecies getAllele0() {
        return species0;
    }

    @Override
    public IAlleleSpecies getAllele1() {
        return species1;
    }

    @Override
    public float getBaseChance() {
        return chance;
    }

    @Override
    public IAllele[] getTemplate() {
        return template;
    }

    @Override
    public boolean isPartner(IAllele allele) {
        return species0.getUID().equals(allele.getUID())
                || species1.getUID().equals(allele.getUID());
    }

    @Override
    public IAllele getPartner(IAllele allele) {
        if (species0.getUID().equals(allele.getUID())) {
            return species1;
        } else if (species1.getUID().equals(allele.getUID())) {
            return species0;
        } else {
            throw new IllegalArgumentException(
                    "Tried to get partner for allele that is not part of this mutation."
            );
        }
    }

    @Override
    public boolean isSecret() {
        return isSecret;
    }

    @Override
    public String toString() {
        MoreObjects.ToStringHelper stringHelper = MoreObjects.toStringHelper(this)
                .add("first", species0)
                .add("second", species1)
                .add("result", template[0]);

        if (!specialConditions.isEmpty()) {
            stringHelper.add("conditions", getSpecialConditions());
        }

        return stringHelper.toString();
    }
}
