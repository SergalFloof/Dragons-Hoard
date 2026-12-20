package dragonshoard.arboretum.cultivation.blocks;

import dragonshoard.arboretum.core.blocks.IBlockTypeCustom;
import dragonshoard.arboretum.core.blocks.IMachineProperties;

/**
 * Legacy single-block planter types are temporarily disabled.
 */
public enum BlockTypePlanter implements IBlockTypeCustom {
    ;

    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    @Override
    public IMachineProperties<?> getMachineProperties() {
        throw new UnsupportedOperationException("Single-block cultivation machines are disabled");
    }
}
