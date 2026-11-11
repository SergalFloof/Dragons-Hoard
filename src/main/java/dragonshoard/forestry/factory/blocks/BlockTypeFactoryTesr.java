package forestry.factory.blocks;

import forestry.core.blocks.IBlockTypeTesr;
import forestry.core.blocks.IMachinePropertiesTesr;
import forestry.core.blocks.MachinePropertiesTesr;
import forestry.core.config.Constants;
import forestry.core.proxy.Proxies;
import forestry.core.tiles.TileBase;
import forestry.core.tiles.TileMill;
import java.util.function.Supplier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import forestry.factory.tiles.TileBottler;
import forestry.factory.tiles.TileCarpenter;
import forestry.factory.tiles.TileCentrifuge;
import forestry.factory.tiles.TileFermenter;
import forestry.factory.tiles.TileMillRainmaker;
import forestry.factory.tiles.TileMoistener;
import forestry.factory.tiles.TileSqueezer;
import forestry.factory.tiles.TileStill;
import forestry.registration.BlockEntityRegistration;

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
		Proxies.render.setRenderDefaultMachine(machineProperties, Constants.TEXTURE_PATH_BLOCKS + "/" + name + "_");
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
		Proxies.render.setRenderMill(machineProperties, renderMillTexture);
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
