
package dragonshoard.arboretum.arboriculture.blocks;

import dragonshoard.arboretum.arboriculture.tiles.TileArboristChest;
import dragonshoard.arboretum.core.blocks.IBlockTypeTesr;
import dragonshoard.arboretum.core.blocks.IMachinePropertiesTesr;
import dragonshoard.arboretum.core.blocks.MachinePropertiesTesr;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.proxy.Proxies;
import dragonshoard.arboretum.core.tiles.TileNaturalistChest;
import dragonshoard.arboretum.registration.BlockEntityRegistration;
import net.minecraft.world.phys.AABB;

public enum BlockTypeArboricultureTesr implements IBlockTypeTesr {

    ARB_CHEST(
            TileArboristChest.class,
            "arb_chest",
            "arbchest",
            TileNaturalistChest.CHEST_BOUNDING_BOX,
            BlockEntityRegistration.ARBORIST_CHEST
    );

    public static final BlockTypeArboricultureTesr[] VALUES = values();

    private final IMachinePropertiesTesr<?> machineProperties;

    <T extends TileArboristChest> BlockTypeArboricultureTesr(
            Class<T> tileClass,
            String name,
            String textureName,
            AABB boundingBox,
            java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<T>> blockEntityType
    ) {
        MachinePropertiesTesr<T> properties =
                new MachinePropertiesTesr<>(
                        tileClass,
                        name,
                        boundingBox,
                        Constants.ASSETS + ":block/" + name + ".0",
                        false
                );

        properties.setBlockEntityType(blockEntityType);
        Proxies.common.setRenderChest(properties, textureName);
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
