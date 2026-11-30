
package dragonshoard.forestry.arboriculture.blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.core.blocks.properties.PropertyAllele;
import dragonshoard.forestry.core.config.Constants;

public class PropertyTree extends PropertyAllele<IAlleleTreeSpecies> {

    public PropertyTree(String name) {
        super(name, IAlleleTreeSpecies.class);
    }

    @Override
    public List<IAlleleTreeSpecies> getPossibleValues() {
        List<IAlleleTreeSpecies> trees = new ArrayList<>();

        for (IAllele allele : AlleleManager.alleleRegistry.getRegisteredAlleles().values()) {
            if (allele instanceof IAlleleTreeSpecies tree) {
                trees.add(tree);
            }
        }

        return trees;
    }

    @Override
    public String getName(IAlleleTreeSpecies value) {
        return value.getUID()
                .replace(Constants.ASSETS + ".tree", "")
                .toLowerCase(Locale.ENGLISH);
    }

    @Override
    public Optional<IAlleleTreeSpecies> getValue(String value) {
        for (IAlleleTreeSpecies tree : getPossibleValues()) {
            if (getName(tree).equals(value)) {
                return Optional.of(tree);
            }
        }

        return Optional.empty();
    }
}
