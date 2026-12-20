
package dragonshoard.arboretum.lepidopterology.blocks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.lepidopterology.IAlleleButterflyCocoon;
import dragonshoard.arboretum.lepidopterology.genetics.alleles.ButterflyAlleles;
import net.minecraft.world.level.block.state.properties.Property;

public class PropertyCocoon extends Property<IAlleleButterflyCocoon> {

    private static final Map<String, IAlleleButterflyCocoon> NAMES_MAP =
            new HashMap<>();

    public PropertyCocoon(String name) {
        super(name, IAlleleButterflyCocoon.class);
    }

    @Override
    public List<IAlleleButterflyCocoon> getPossibleValues() {
        List<IAlleleButterflyCocoon> cocoons =
                new ArrayList<>(ButterflyAlleles.cocoonAlleles);

        if (AlleleManager.alleleRegistry != null) {
            for (IAllele allele :
                    AlleleManager.alleleRegistry.getRegisteredAlleles().values()) {

                if (allele instanceof IAlleleButterflyCocoon cocoon
                        && !cocoons.contains(cocoon)) {
                    cocoons.add(cocoon);
                }
            }
        }

        return cocoons;
    }

    @Override
    public String getName(IAlleleButterflyCocoon value) {
        return value.getCocoonName();
    }

    @Override
    public Optional<IAlleleButterflyCocoon> getValue(String value) {
        if (NAMES_MAP.isEmpty()) {
            for (IAlleleButterflyCocoon cocoon : getPossibleValues()) {
                NAMES_MAP.put(getName(cocoon), cocoon);
            }
        }

        return Optional.ofNullable(NAMES_MAP.get(value));
    }
}
