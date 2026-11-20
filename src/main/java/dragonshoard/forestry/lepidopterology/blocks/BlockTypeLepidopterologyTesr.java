
package dragonshoard.forestry.lepidopterology.blocks;

import net.minecraft.world.phys.AABB;

import dragonshoard.forestry.core.blocks.IBlockTypeTesr;
import dragonshoard.forestry.core.blocks.IMachinePropertiesTesr;
import dragonshoard.forestry.core.blocks.MachinePropertiesTesr;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.proxy.Proxies;
import dragonshoard.forestry.core.tiles.TileNaturalistChest;
import dragonshoard.forestry.lepidopterology.tiles.TileLepidopteristChest;
import dragonshoard.forestry.registration.BlockEntityRegistration;

public enum BlockTypeLepidopterologyTesr implements IBlockTypeTesr {

    LEPICHEST(
            TileLepidopteristChest.class,
            "lepi_chest",
            "lepichest",
            TileNaturalistChest.CHEST_BOUNDING_BOX,
            BlockEntityRegistration.LEPIDOPTERIST_CHEST
    );

    public static final BlockTypeLepidopterologyTesr[] VALUES = values();

    private final IMachinePropertiesTesr<?> machineProperties;

    <T extends TileLepidopteristChest> BlockTypeLepidopterologyTesr(
            Class<T> teClass,
            String name,
            String renderName,
            AABB boundingBox,
            java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<T>> blockEntityType
    ) {
        MachinePropertiesTesr<T> properties = new MachinePropertiesTesr<>(
                teClass,
                name,
                boundingBox,
                Constants.MOD_ID + ":blocks/" + name + ".0",
                false
        );

        properties.setBlockEntityType(blockEntityType);
        Proxies.common.setRenderChest(properties, renderName);
        this.machineProperties = properties;
    }

    @Override
    public IMachinePropertiesTesr<?> getMachineProperties() {
        return machineProperties;
    }

    @Override
    public String getSerializedName() {
        return machineProperties.getSerializedName();
    }
}
