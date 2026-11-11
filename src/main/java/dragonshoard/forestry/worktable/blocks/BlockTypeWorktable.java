package dragonshoard.forestry.worktable.blocks;

import net.minecraft.util.StringRepresentable;

import dragonshoard.forestry.core.blocks.IBlockType;
import dragonshoard.forestry.core.blocks.IMachineProperties;
import dragonshoard.forestry.core.blocks.MachineProperties;
import dragonshoard.forestry.core.tiles.TileForestry;
import dragonshoard.forestry.worktable.tiles.TileWorktable;
import dragonshoard.forestry.registration.BlockEntityRegistration;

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