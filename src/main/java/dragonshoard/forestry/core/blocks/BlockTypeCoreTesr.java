package forestry.core.blocks;

import forestry.core.config.Constants;
import forestry.core.proxy.Proxies;
import forestry.core.tiles.TileAnalyzer;
import forestry.registration.BlockEntityRegistration;

public enum BlockTypeCoreTesr implements IBlockTypeTesr {
	ANALYZER(createAnalyzerProperties(TileAnalyzer.class, "analyzer", BlockEntityRegistration.ANALYZER));

	public static final BlockTypeCoreTesr[] VALUES = values();

	private final IMachinePropertiesTesr machineProperties;

	private static IMachinePropertiesTesr<TileAnalyzer> createAnalyzerProperties(Class<TileAnalyzer> teClass, String name, java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<TileAnalyzer>> blockEntityType) {
		MachinePropertiesTesr<TileAnalyzer> machineProperties = new MachinePropertiesTesr<>(
                teClass,
                name,
                Constants.MOD_ID + ":block/" + name + ".0",
                false
        );
		machineProperties.setBlockEntityType(blockEntityType);
		Proxies.render.setRendererAnalyzer(machineProperties);
		return machineProperties;
	}

	BlockTypeCoreTesr(IMachinePropertiesTesr machineProperties) {
		this.machineProperties = machineProperties;
	}

	@Override
	public IMachinePropertiesTesr getMachineProperties() {
		return machineProperties;
	}

	@Override
	public String getSerializedName() {
	    return getMachineProperties().getSerializedName();
	}
}
