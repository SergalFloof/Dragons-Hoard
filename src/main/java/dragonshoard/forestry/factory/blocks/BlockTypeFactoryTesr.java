package dragonshoard.forestry.factory.blocks;

import dragonshoard.forestry.core.blocks.IBlockTypeTesr;
import dragonshoard.forestry.core.blocks.IMachinePropertiesTesr;
import dragonshoard.forestry.core.blocks.MachinePropertiesTesr;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.proxy.Proxies;
import dragonshoard.forestry.core.tiles.TileBase;
import dragonshoard.forestry.core.tiles.TileMill;
import java.util.function.Supplier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import dragonshoard.forestry.factory.tiles.TileBottler;
import dragonshoard.forestry.factory.tiles.TileCarpenter;
import dragonshoard.forestry.factory.tiles.TileCentrifuge;
import dragonshoard.forestry.factory.tiles.TileFermenter;
import dragonshoard.forestry.factory.tiles.TileMillRainmaker;
import dragonshoard.forestry.factory.tiles.TileMoistener;
import dragonshoard.forestry.factory.tiles.TileSqueezer;
import dragonshoard.forestry.factory.tiles.TileStill;
import dragonshoard.forestry.registration.BlockEntityRegistration;

public enum BlockTypeFactoryTesr implements IBlockTypeTesr {
	BOTTLER(TileBottler.class, "bottler", BlockEntityRegistration.BOTTLER),
	CARPENTER(TileCarpenter.class, "carpenter", BlockEntityRegistration.CARPENTER),
	CENTRIFUGE(TileCentrifuge.class, "centrifuge", BlockEntityRegistration.CENTRIFUGE),
	FERMENTER(TileFermenter.class, "fermenter", BlockEntityRegistration.FERMENTER),
	MOISTENER(TileMoistener.class, "moistener", BlockEntityRegistration.MOISTENER),
	SQUEEZER(TileSqueezer.class, "squeezer", BlockEntityRegistration.SQUEEZER),
	STILL(TileStill.class, "still", BlockEntityRegistration.STILL),
	RAINMAKER(TileMillRainmaker.class, "rainmaker", Constants.TEXTURE_PATH_BLOCKS + "/rainmaker_", BlockEntityRegistration.RAINMAKER);

	public static final BlockTypeFactoryTesr[] VALUES = values();

	private final IMachinePropertiesTesr<?> machineProperties;

	<T extends TileBase> BlockTypeFactoryTesr(Class<T> teClass, String name, Supplier<BlockEntityType<T>> blockEntityType) {
		MachinePropertiesTesr<T> machineProperties = new MachinePropertiesTesr<>(
                teClass,
                name,
                Constants.MOD_ID + ":block/" + name + ".0",
                false
        );
		machineProperties.setBlockEntityType(blockEntityType);
		Proxies.common.setRenderDefaultMachine(machineProperties, Constants.TEXTURE_PATH_BLOCKS + "/" + name + "_");
		this.machineProperties = machineProperties;
	}

	<T extends TileMill> BlockTypeFactoryTesr(Class<T> teClass, String name, String renderMillTexture, Supplier<BlockEntityType<T>> blockEntityType) {
		MachinePropertiesTesr<T> machineProperties = new MachinePropertiesTesr<>(
                teClass,
                name,
                Constants.MOD_ID + ":blocks/" + name + ".0",
                false
        );
		machineProperties.setBlockEntityType(blockEntityType);
		Proxies.common.setRenderMill(machineProperties, renderMillTexture);
		this.machineProperties = machineProperties;
	}

	@Override
	public IMachinePropertiesTesr<?> getMachineProperties() {
		return machineProperties;
	}

	@Override
	public String getSerializedName() {
		return getMachineProperties().getSerializedName();
	}
}
