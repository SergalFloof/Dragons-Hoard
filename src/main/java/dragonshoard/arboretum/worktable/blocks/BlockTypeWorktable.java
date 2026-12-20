package dragonshoard.arboretum.worktable.blocks;

import dragonshoard.arboretum.core.blocks.IBlockType;
import dragonshoard.arboretum.core.blocks.IMachineProperties;
import dragonshoard.arboretum.core.blocks.MachineProperties;
import dragonshoard.arboretum.core.tiles.TileForestry;
import dragonshoard.arboretum.registration.BlockEntityRegistration;
import dragonshoard.arboretum.worktable.tiles.TileWorktable;
import net.minecraft.util.StringRepresentable;

public enum BlockTypeWorktable implements IBlockType {

    WORKTABLE(TileWorktable.class, "worktable", BlockEntityRegistration.WORKTABLE);

    public static final BlockTypeWorktable[] VALUES = values();

    private final IMachineProperties<?> machineProperties;

    <T extends TileForestry> BlockTypeWorktable(
            Class<T> teClass,
            String name,
            java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<T>> blockEntityType
    ) {
        MachineProperties<T> properties = new MachineProperties<>(teClass, name);
        properties.setBlockEntityType(blockEntityType);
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