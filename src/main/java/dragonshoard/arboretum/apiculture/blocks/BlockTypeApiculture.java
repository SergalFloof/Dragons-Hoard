package dragonshoard.arboretum.apiculture.blocks;

import dragonshoard.arboretum.apiculture.tiles.TileApiary;
import dragonshoard.arboretum.apiculture.tiles.TileBeeHouse;
import dragonshoard.arboretum.core.blocks.IBlockType;
import dragonshoard.arboretum.core.blocks.IMachineProperties;
import dragonshoard.arboretum.core.blocks.MachineProperties;
import dragonshoard.arboretum.core.tiles.TileForestry;
import dragonshoard.arboretum.registration.BlockEntityRegistration;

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