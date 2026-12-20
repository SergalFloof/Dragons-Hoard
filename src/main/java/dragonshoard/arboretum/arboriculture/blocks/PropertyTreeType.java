
package dragonshoard.arboretum.arboriculture.blocks;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

import dragonshoard.arboretum.arboriculture.genetics.TreeDefinition;
import net.minecraft.world.level.block.state.properties.Property;

public class PropertyTreeType extends Property<TreeDefinition> {

    public static int getBlockCount(int variantsPerBlock) {
        return (int) Math.ceil(
                (float) TreeDefinition.VALUES.length / variantsPerBlock
        );
    }

    public static PropertyTreeType create(
            String name,
            int blockNumber,
            int variantsPerBlock) {

        int minMeta = blockNumber * variantsPerBlock;
        int maxMeta = minMeta + variantsPerBlock - 1;

        Collection<TreeDefinition> allowedValues = new ArrayList<>();

        for (TreeDefinition tree : TreeDefinition.VALUES) {
            int metadata = tree.getMetadata();

            if (metadata >= minMeta && metadata <= maxMeta) {
                allowedValues.add(tree);
            }
        }

        return new PropertyTreeType(name, TreeDefinition.class, allowedValues);
    }

    private final Collection<TreeDefinition> allowedValues;

    protected PropertyTreeType(
            String name,
            Class<TreeDefinition> valueClass,
            Collection<TreeDefinition> allowedValues) {

        super(name, valueClass);
        this.allowedValues = Collections.unmodifiableCollection(
                new ArrayList<>(allowedValues)
        );
    }

    @Override
    public Collection<TreeDefinition> getPossibleValues() {
        return allowedValues;
    }

    /**
     * Retained for compatibility with existing Forestry code.
     */
    public Collection<TreeDefinition> getAllowedValues() {
        return allowedValues;
    }

    @Override
    public String getName(TreeDefinition value) {
        return value.getName();
    }

    @Override
    public Optional<TreeDefinition> getValue(String name) {
        for (TreeDefinition tree : allowedValues) {
            if (tree.getName().equals(name)) {
                return Optional.of(tree);
            }
        }

        return Optional.empty();
    }

    public TreeDefinition getFirstType() {
        return allowedValues.iterator().next();
    }
}
