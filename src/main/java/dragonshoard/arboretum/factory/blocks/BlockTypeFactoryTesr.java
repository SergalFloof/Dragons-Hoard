package dragonshoard.arboretum.factory.blocks;

import java.util.function.Supplier;

import dragonshoard.arboretum.core.blocks.IBlockTypeTesr;
import dragonshoard.arboretum.core.blocks.IMachinePropertiesTesr;
import dragonshoard.arboretum.core.blocks.MachinePropertiesTesr;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.proxy.Proxies;
import dragonshoard.arboretum.core.tiles.TileBase;
import dragonshoard.arboretum.core.tiles.TileMill;
import dragonshoard.arboretum.factory.tiles.TileBottler;
import dragonshoard.arboretum.factory.tiles.TileCarpenter;
import dragonshoard.arboretum.factory.tiles.TileCentrifuge;
import dragonshoard.arboretum.factory.tiles.TileFermenter;
import dragonshoard.arboretum.factory.tiles.TileMillRainmaker;
import dragonshoard.arboretum.factory.tiles.TileMoistener;
import dragonshoard.arboretum.factory.tiles.TileSqueezer;
import dragonshoard.arboretum.factory.tiles.TileStill;
import dragonshoard.arboretum.registration.BlockEntityRegistration;
import net.minecraft.world.level.block.entity.BlockEntityType;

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
                Constants.ASSETS + ":block/" + name + ".0",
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
