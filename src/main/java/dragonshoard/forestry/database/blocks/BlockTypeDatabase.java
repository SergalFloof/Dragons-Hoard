
package dragonshoard.forestry.database.blocks;

import dragonshoard.forestry.core.blocks.IBlockTypeCustom;
import dragonshoard.forestry.core.blocks.IMachineProperties;
import dragonshoard.forestry.core.blocks.MachineProperties;
import dragonshoard.forestry.core.tiles.TileForestry;
import dragonshoard.forestry.database.tiles.TileDatabase;
import dragonshoard.forestry.registration.BlockEntityRegistration;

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
