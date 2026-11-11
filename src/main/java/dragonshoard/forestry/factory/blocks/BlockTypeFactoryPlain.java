package forestry.factory.blocks;

import java.util.function.Supplier;

import net.minecraft.world.level.block.entity.BlockEntityType;

import forestry.core.blocks.IBlockType;
import forestry.core.blocks.IMachineProperties;
import forestry.core.blocks.MachineProperties;
import forestry.core.tiles.TileForestry;
import forestry.factory.tiles.TileFabricator;
import forestry.factory.tiles.TileRaintank;
import forestry.registration.BlockEntityRegistration;

public enum BlockTypeFactoryPlain implements IBlockType {

    FABRICATOR(TileFabricator.class, "fabricator", BlockEntityRegistration.FABRICATOR),
    RAINTANK(TileRaintank.class, "raintank", BlockEntityRegistration.RAINTANK);

    public static final BlockTypeFactoryPlain[] VALUES = values();

    private final IMachineProperties machineProperties;

    <T extends TileForestry> BlockTypeFactoryPlain(
            Class<T> teClass,
            String name,
            Supplier<BlockEntityType<T>> blockEntityType) {
        MachineProperties<T> properties = new MachineProperties<>(teClass, name);
        properties.setBlockEntityType(blockEntityType);
        this.machineProperties = properties;
    }

    @Override
    public IMachineProperties getMachineProperties() {
        return machineProperties;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}