package forestry.climatology.blocks;

import forestry.climatology.tiles.TileHabitatFormer;
import forestry.core.blocks.IBlockTypeCustom;
import forestry.core.blocks.IMachineProperties;
import forestry.core.blocks.MachineProperties;
import forestry.registration.BlockEntityRegistration;

public enum BlockTypeClimatology implements IBlockTypeCustom {

    HABITAT_FORMER;

    private final IMachineProperties<?> machineProperties;

    BlockTypeClimatology() {
        MachineProperties<TileHabitatFormer> properties =
                new MachineProperties<>(TileHabitatFormer.class, "habitat_former");

        properties.setBlockEntityType(BlockEntityRegistration.HABITAT_FORMER);
        this.machineProperties = properties;
    }

    @Override
    public IMachineProperties<?> getMachineProperties() {
        return machineProperties;
    }

    @Override
    public String getSerializedName() {
        return machineProperties.getSerializedName();
    }
}
