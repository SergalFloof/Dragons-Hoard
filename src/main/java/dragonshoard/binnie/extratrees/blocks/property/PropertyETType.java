
package dragonshoard.binnie.extratrees.blocks.property;

import dragonshoard.binnie.extratrees.genetics.ETTreeDefinition;

import net.minecraft.world.level.block.state.properties.EnumProperty;

import java.util.Collection;
import java.util.List;

public class PropertyETType extends EnumProperty<ETTreeDefinition> {

    protected PropertyETType(
            String name,
            Class<ETTreeDefinition> valueClass,
            Collection<ETTreeDefinition> allowedValues
    ) {
        super(name, valueClass, allowedValues);
    }

    public static int getBlockCount(int variantsPerBlock) {
        if (variantsPerBlock <= 0) {
            throw new IllegalArgumentException(
                    "variantsPerBlock must be greater than zero"
            );
        }

        return (int) Math.ceil(
                (double) ETTreeDefinition.VALUES.length / variantsPerBlock
        );
    }

    public static PropertyETType create(
            String name,
            int blockNumber,
            int variantsPerBlock
    ) {
        if (blockNumber < 0) {
            throw new IllegalArgumentException(
                    "blockNumber cannot be negative"
            );
        }

        if (variantsPerBlock <= 0) {
            throw new IllegalArgumentException(
                    "variantsPerBlock must be greater than zero"
            );
        }

        int minMetadata = blockNumber * variantsPerBlock;
        int maxMetadata = minMetadata + variantsPerBlock - 1;

        List<ETTreeDefinition> allowedValues =
                java.util.Arrays.stream(ETTreeDefinition.VALUES)
                        .filter(tree -> tree.getMetadata() >= minMetadata
                                && tree.getMetadata() <= maxMetadata)
                        .toList();

        if (allowedValues.isEmpty()) {
            throw new IllegalArgumentException(
                    "No tree types available for block " + blockNumber
            );
        }

        return new PropertyETType(name, ETTreeDefinition.class, allowedValues);
    }

    public ETTreeDefinition getFirstType() {
        return getPossibleValues().iterator().next();
    }
}
