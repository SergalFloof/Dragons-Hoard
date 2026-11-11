package dragonshoard.forestry.energy.blocks;

import java.util.function.Supplier;

import net.minecraft.world.level.block.entity.BlockEntityType;

import dragonshoard.forestry.core.blocks.IBlockTypeTesr;
import dragonshoard.forestry.core.blocks.IMachinePropertiesTesr;
import dragonshoard.forestry.core.blocks.MachinePropertiesTesr;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.tiles.TileEngine;
import dragonshoard.forestry.energy.ModuleEnergy;
import dragonshoard.forestry.energy.tiles.TileEngineBiogas;
import dragonshoard.forestry.energy.tiles.TileEngineClockwork;
import dragonshoard.forestry.energy.tiles.TileEnginePeat;
import dragonshoard.forestry.registration.BlockEntityRegistration;

public enum BlockTypeEngine implements IBlockTypeTesr {
    PEAT(createEngineProperties(
            TileEnginePeat.class,
            "peat",
            "/engine_copper",
            BlockEntityRegistration.PEAT_ENGINE
    )),
    BIOGAS(createEngineProperties(
            TileEngineBiogas.class,
            "biogas",
            "/engine_bronze",
            BlockEntityRegistration.BIOGAS_ENGINE
    )),
    CLOCKWORK(createEngineProperties(
            TileEngineClockwork.class,
            "clockwork",
            "/engine_clock",
            BlockEntityRegistration.CLOCKWORK_ENGINE
    ));

    public static final BlockTypeEngine[] VALUES = values();

    private final IMachinePropertiesTesr<?> machineProperties;

    BlockTypeEngine(IMachinePropertiesTesr<?> machineProperties) {
        this.machineProperties = machineProperties;
    }

    private static <T extends TileEngine> IMachinePropertiesTesr<T> createEngineProperties(
            Class<T> tileClass,
            String name,
            String textureName,
            Supplier<BlockEntityType<T>> blockEntityType) {

        MachinePropertiesTesr<T> properties =
                new MachinePropertiesTesr<>(
                        tileClass,
                        name,
                        Constants.MOD_ID + ":block" + textureName + ".0",
                        false
                );

        properties.setBlockEntityType(blockEntityType);

        ModuleEnergy.proxy.setRenderDefaultEngine(
                properties,
                "textures/block" + textureName + "_"
        );

        return properties;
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
