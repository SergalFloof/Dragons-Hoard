package dragonshoard.forestry.apiculture.blocks;

import net.minecraft.world.phys.AABB;

import dragonshoard.forestry.apiculture.tiles.TileApiaristChest;
import dragonshoard.forestry.core.blocks.IBlockTypeTesr;
import dragonshoard.forestry.core.blocks.IMachinePropertiesTesr;
import dragonshoard.forestry.core.blocks.MachinePropertiesTesr;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.proxy.Proxies;
import dragonshoard.forestry.core.tiles.TileNaturalistChest;
import dragonshoard.forestry.registration.BlockEntityRegistration;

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