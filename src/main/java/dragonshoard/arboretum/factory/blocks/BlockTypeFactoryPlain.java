package dragonshoard.arboretum.factory.blocks;

import java.util.function.Supplier;

import dragonshoard.arboretum.core.blocks.IBlockType;
import dragonshoard.arboretum.core.blocks.IMachineProperties;
import dragonshoard.arboretum.core.blocks.MachineProperties;
import dragonshoard.arboretum.core.tiles.TileForestry;
import dragonshoard.arboretum.factory.tiles.TileFabricator;
import dragonshoard.arboretum.factory.tiles.TileRaintank;
import dragonshoard.arboretum.registration.BlockEntityRegistration;
import net.minecraft.world.level.block.entity.BlockEntityType;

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