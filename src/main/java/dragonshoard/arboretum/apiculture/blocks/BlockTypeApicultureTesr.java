package dragonshoard.arboretum.apiculture.blocks;

import dragonshoard.arboretum.apiculture.tiles.TileApiaristChest;
import dragonshoard.arboretum.core.blocks.IBlockTypeTesr;
import dragonshoard.arboretum.core.blocks.IMachinePropertiesTesr;
import dragonshoard.arboretum.core.blocks.MachinePropertiesTesr;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.proxy.Proxies;
import dragonshoard.arboretum.core.tiles.TileNaturalistChest;
import dragonshoard.arboretum.registration.BlockEntityRegistration;
import net.minecraft.world.phys.AABB;

public enum BlockTypeApicultureTesr implements IBlockTypeTesr {

    APIARIST_CHEST(
            TileApiaristChest.class,
            "api_chest",
            "apiaristchest",
            TileNaturalistChest.CHEST_BOUNDING_BOX,
            BlockEntityRegistration.APIARIST_CHEST
    );

    public static final BlockTypeApicultureTesr[] VALUES = values();

    private final IMachinePropertiesTesr<?> machineProperties;

    <T extends TileApiaristChest> BlockTypeApicultureTesr(
            Class<T> teClass,
            String name,
            String textureName,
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