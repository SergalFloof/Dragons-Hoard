package dragonshoard.forestry.botany.blocks.properties;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.api.botany.genetics.IAlleleFlowerSpecies;
import dragonshoard.forestry.api.botany.genetics.IFlowerType;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import net.minecraft.world.level.block.state.properties.Property;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class PropertyFlower<I extends IFlowerType<I>> extends Property<I> {

    public PropertyFlower(String name, Class<I> flowerTypeClass) {
        super(name, flowerTypeClass);
    }

    @Override
    public List<I> getPossibleValues() {
        List<I> flowerTypes = new ArrayList<>();

        for (IAllele allele : AlleleManager.alleleRegistry.getRegisteredAlleles().values()) {
            if (allele instanceof IAlleleFlowerSpecies flowerSpecies) {
                IFlowerType<?> flowerType = flowerSpecies.getType();

                @SuppressWarnings("unchecked")
                I type = (I) flowerType;

                if (!flowerTypes.contains(type)) {
                    flowerTypes.add(type);
                }
            }
        }

        return flowerTypes;
    }

    @Override
    public String getName(I value) {
        return value.getName().toLowerCase(Locale.ENGLISH);
    }

    @Override
    public Optional<I> getValue(String value) {
        String alleleUid = Constants.BOTANY_MOD_ID + ".flower" + StringUtils.capitalize(value);
        IAllele allele = AlleleManager.alleleRegistry.getAllele(alleleUid);

        if (allele instanceof IAlleleFlowerSpecies flowerSpecies) {
            @SuppressWarnings("unchecked")
            I flowerType = (I) flowerSpecies.getType();

            return Optional.of(flowerType);
        }

        return Optional.empty();
    }
}