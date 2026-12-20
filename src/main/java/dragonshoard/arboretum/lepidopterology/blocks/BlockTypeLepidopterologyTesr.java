
package dragonshoard.arboretum.lepidopterology.blocks;

import dragonshoard.arboretum.core.blocks.IBlockTypeTesr;
import dragonshoard.arboretum.core.blocks.IMachinePropertiesTesr;
import dragonshoard.arboretum.core.blocks.MachinePropertiesTesr;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.proxy.Proxies;
import dragonshoard.arboretum.core.tiles.TileNaturalistChest;
import dragonshoard.arboretum.lepidopterology.tiles.TileLepidopteristChest;
import dragonshoard.arboretum.registration.BlockEntityRegistration;
import net.minecraft.world.phys.AABB;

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
                Constants.ASSETS + ":block/" + name + ".0",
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
