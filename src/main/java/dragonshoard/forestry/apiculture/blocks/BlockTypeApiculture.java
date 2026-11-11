package dragonshoard.forestry.apiculture.blocks;

import dragonshoard.forestry.apiculture.tiles.TileApiary;
import dragonshoard.forestry.apiculture.tiles.TileBeeHouse;
import dragonshoard.forestry.core.blocks.IBlockType;
import dragonshoard.forestry.core.blocks.IMachineProperties;
import dragonshoard.forestry.core.blocks.MachineProperties;
import dragonshoard.forestry.core.tiles.TileForestry;
import dragonshoard.forestry.registration.BlockEntityRegistration;

public enum BlockTypeApiculture implements IBlockType {

    APIARY(TileApiary.class, "apiary", BlockEntityRegistration.APIARY),
    BEE_HOUSE(TileBeeHouse.class, "bee_house", BlockEntityRegistration.BEE_HOUSE);

    public static final BlockTypeApiculture[] VALUES = values();

    private final IMachineProperties<?> machineProperties;

    <T extends TileForestry> BlockTypeApiculture(
            Class<T> tileClass,
            String name,
            java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<T>> blockEntityType
    ) {
        MachineProperties<T> properties = new MachineProperties<>(tileClass, name);
        properties.setBlockEntityType(blockEntityType);
        this.machineProperties = properties;
    }

    @Override
    public IMachineProperties<?> getMachineProperties() {
        return this.machineProperties;
    }

    @Override
    public String getSerializedName() {
        return this.machineProperties.getSerializedName();
    }

    public String getName() {
        return getSerializedName();
    }

}