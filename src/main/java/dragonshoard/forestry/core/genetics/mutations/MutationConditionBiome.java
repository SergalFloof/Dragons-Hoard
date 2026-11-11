
package dragonshoard.forestry.core.genetics.mutations;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import dragonshoard.forestry.api.climate.IClimateProvider;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IGenome;
import dragonshoard.forestry.api.genetics.IMutationCondition;
import dragonshoard.forestry.core.utils.Translator;

public class MutationConditionBiome implements IMutationCondition {

    private final List<TagKey<Biome>> validBiomeTags;

    @SafeVarargs
    public MutationConditionBiome(TagKey<Biome>... biomeTags) {
        this.validBiomeTags = Arrays.asList(biomeTags);
    }

    @Override
    public float getChance(
            Level world,
            BlockPos pos,
            IAllele allele0,
            IAllele allele1,
            IGenome genome0,
            IGenome genome1,
            IClimateProvider climate) {

    	Holder<Biome> biomeHolder = Holder.direct(climate.getBiome());

    	for (TagKey<Biome> biomeTag : validBiomeTags) {
    	    if (biomeHolder.is(biomeTag)) {
    	        return 1;
    	    }
    	
        }

        return 0;
    }

    @Override
    public String getDescription() {
        if (validBiomeTags.isEmpty()) {
            return "";
        }

        String biomeTypes = validBiomeTags.stream()
                .map(tag -> tag.location().getPath().toLowerCase(Locale.ENGLISH))
                .collect(Collectors.joining(", "));

        if (validBiomeTags.size() > 1) {
            return Translator.translateToLocalFormatted(
                    "for.mutation.condition.biome.multiple",
                    biomeTypes
            );
        }

        return Translator.translateToLocalFormatted(
                "for.mutation.condition.biome.single",
                biomeTypes
        );
    }
}
