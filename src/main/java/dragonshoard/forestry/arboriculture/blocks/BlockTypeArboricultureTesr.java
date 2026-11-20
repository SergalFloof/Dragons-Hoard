
package dragonshoard.forestry.arboriculture.blocks;

import net.minecraft.world.phys.AABB;

import dragonshoard.forestry.arboriculture.tiles.TileArboristChest;
import dragonshoard.forestry.core.blocks.IBlockTypeTesr;
import dragonshoard.forestry.core.blocks.IMachinePropertiesTesr;
import dragonshoard.forestry.core.blocks.MachinePropertiesTesr;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.proxy.Proxies;
import dragonshoard.forestry.core.tiles.TileNaturalistChest;
import dragonshoard.forestry.registration.BlockEntityRegistration;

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
                        Constants.MOD_ID + ":blocks/" + name + ".0",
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
