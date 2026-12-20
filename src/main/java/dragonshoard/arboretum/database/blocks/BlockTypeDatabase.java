
package dragonshoard.arboretum.database.blocks;

import dragonshoard.arboretum.core.blocks.IBlockTypeCustom;
import dragonshoard.arboretum.core.blocks.IMachineProperties;
import dragonshoard.arboretum.core.blocks.MachineProperties;
import dragonshoard.arboretum.core.tiles.TileForestry;
import dragonshoard.arboretum.database.tiles.TileDatabase;
import dragonshoard.arboretum.registration.BlockEntityRegistration;

public enum BlockTypeDatabase implements IBlockTypeCustom {

    DATABASE(TileDatabase.class, "database", BlockEntityRegistration.DATABASE);

    public static final BlockTypeDatabase[] VALUES = values();

    private final IMachineProperties<?> machineProperties;
    private final String name;

    <T extends TileForestry> BlockTypeDatabase(Class<T> tileClass, String name, java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<T>> blockEntityType) {
        this.name = name;
        MachineProperties<T> properties = new MachineProperties<>(tileClass, name);
        properties.setBlockEntityType(blockEntityType);
        this.machineProperties = properties;
    }

    @Override
    public IMachineProperties<?> getMachineProperties() {
        return machineProperties;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
