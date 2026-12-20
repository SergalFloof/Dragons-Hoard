package dragonshoard.arboretum.energy.blocks;

import java.util.function.Supplier;

import dragonshoard.arboretum.core.blocks.IBlockTypeTesr;
import dragonshoard.arboretum.core.blocks.IMachinePropertiesTesr;
import dragonshoard.arboretum.core.blocks.MachinePropertiesTesr;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.tiles.TileEngine;
import dragonshoard.arboretum.energy.ModuleEnergy;
import dragonshoard.arboretum.energy.tiles.TileEngineBiogas;
import dragonshoard.arboretum.energy.tiles.TileEngineClockwork;
import dragonshoard.arboretum.energy.tiles.TileEnginePeat;
import dragonshoard.arboretum.registration.BlockEntityRegistration;
import net.minecraft.world.level.block.entity.BlockEntityType;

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
