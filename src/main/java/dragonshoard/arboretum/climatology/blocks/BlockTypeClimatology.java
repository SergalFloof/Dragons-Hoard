package dragonshoard.arboretum.climatology.blocks;

import dragonshoard.arboretum.climatology.tiles.TileHabitatFormer;
import dragonshoard.arboretum.core.blocks.IBlockTypeCustom;
import dragonshoard.arboretum.core.blocks.IMachineProperties;
import dragonshoard.arboretum.core.blocks.MachineProperties;
import dragonshoard.arboretum.registration.BlockEntityRegistration;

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
