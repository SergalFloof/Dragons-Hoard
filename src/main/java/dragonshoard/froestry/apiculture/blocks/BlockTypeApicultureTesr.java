package forestry.apiculture.blocks;

import net.minecraft.world.phys.AABB;

import forestry.apiculture.tiles.TileApiaristChest;
import forestry.core.blocks.IBlockTypeTesr;
import forestry.core.blocks.IMachinePropertiesTesr;
import forestry.core.blocks.MachinePropertiesTesr;
import forestry.core.config.Constants;
import forestry.core.proxy.Proxies;
import forestry.core.tiles.TileNaturalistChest;
import forestry.registration.BlockEntityRegistration;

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
        Proxies.render.setRenderChest(properties, textureName);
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