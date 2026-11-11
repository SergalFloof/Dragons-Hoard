package dragonshoard.forestry.factory.blocks;

import java.util.function.Supplier;

import net.minecraft.world.level.block.entity.BlockEntityType;

import dragonshoard.forestry.core.blocks.IBlockType;
import dragonshoard.forestry.core.blocks.IMachineProperties;
import dragonshoard.forestry.core.blocks.MachineProperties;
import dragonshoard.forestry.core.tiles.TileForestry;
import dragonshoard.forestry.factory.tiles.TileFabricator;
import dragonshoard.forestry.factory.tiles.TileRaintank;
import dragonshoard.forestry.registration.BlockEntityRegistration;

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