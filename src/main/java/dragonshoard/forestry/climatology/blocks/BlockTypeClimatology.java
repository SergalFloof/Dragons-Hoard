package dragonshoard.forestry.climatology.blocks;

import dragonshoard.forestry.climatology.tiles.TileHabitatFormer;
import dragonshoard.forestry.core.blocks.IBlockTypeCustom;
import dragonshoard.forestry.core.blocks.IMachineProperties;
import dragonshoard.forestry.core.blocks.MachineProperties;
import dragonshoard.forestry.registration.BlockEntityRegistration;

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
