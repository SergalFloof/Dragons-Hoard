
package dragonshoard.arboretum.registration;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.function.Consumer;

import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.fuels.EngineBronzeFuel;
import dragonshoard.arboretum.api.fuels.FuelManager;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.fluids.ArboricultureLiquid;
import dragonshoard.arboretum.core.fluids.BlockForestryFluid;
import dragonshoard.arboretum.core.fluids.Fluids;
import dragonshoard.arboretum.core.fluids.IFluidDefinition;
import dragonshoard.arboretum.food.fluids.Alcohol;
import dragonshoard.arboretum.food.fluids.Juice;
import dragonshoard.arboretum.food.fluids.Liqueur;
import dragonshoard.arboretum.food.fluids.MiscFluid;
import dragonshoard.arboretum.food.fluids.Spirit;
import dragonshoard.arboretum.genetics.item.GeneticLiquid;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class FluidRegistration {

	public static final String MOD_ID = Constants.MOD_ID;

	public static final DeferredRegister<FluidType> FLUID_TYPES =
			DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, MOD_ID);

	public static final DeferredRegister<net.minecraft.world.level.material.Fluid> FLUIDS =
			DeferredRegister.create(ForgeRegistries.FLUIDS, MOD_ID);

	public static final DeferredRegister<Block> BLOCKS =
			DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);

	public static final DeferredRegister<Item> ITEMS =
			DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

	private static final Map<String, FluidEntry> ENTRIES = new LinkedHashMap<>();

	public static final FluidEntry BIO_ETHANOL = register(
			"bio.ethanol", 255, 111, 0, 790, 1000, 295, 300, true);

	public static final FluidEntry BIOMASS = register(
			"biomass", 100, 132, 41, 400, 6560, 295, 100, true);

	public static final FluidEntry GLASS = register(
			"glass", 164, 164, 164, 2400, 10000, 1200, 0, true);

	public static final FluidEntry FOR_HONEY = register(
			"for.honey", 255, 196, 35, 1420, 75600, 295, 0, false);

	public static final FluidEntry ICE = register(
			"ice", 175, 242, 255, 520, 1000, 265, 0, false);

	public static final FluidEntry MILK = register(
			"milk", 255, 255, 255, 1030, 3000, 295, 0, false);

	public static final FluidEntry SEED_OIL = register(
			"seed.oil", 255, 255, 168, 885, 5000, 295, 2, true);

	public static final FluidEntry SHORT_MEAD = register(
			"short.mead", 239, 154, 56, 1000, 1200, 295, 4, true);
	private static final Map<ResourceLocation, RegistryObject<FlowingFluid>>
    DEFINITION_FLUIDS = new LinkedHashMap<>();
	
	private static final Map<ResourceLocation,
    dragonshoard.arboretum.core.fluids.FluidType>
    DEFINITION_TYPES = new LinkedHashMap<>();

	private FluidRegistration() {
	}

	public static void register(IEventBus modEventBus) {
		FLUID_TYPES.register(modEventBus);
		FLUIDS.register(modEventBus);
		BLOCKS.register(modEventBus);
		ITEMS.register(modEventBus);
	}

	/**
	 * Registers the fluids used as fuel by the Bronze Engine.
	 *
	 * Must be called after FuelManager.bronzeEngineFuel has been initialized.
	 */
	public static void registerEngineFuels() {
		Fluid biomass = Fluids.BIOMASS.getFluid();
		if (biomass != null) {
			FuelManager.bronzeEngineFuel.put(
					biomass,
					new EngineBronzeFuel(
							biomass,
							Constants.ENGINE_FUEL_VALUE_BIOMASS,
							(int) (Constants.ENGINE_CYCLE_DURATION_BIOMASS
									* ForestryAPI.activeMode.getFloatSetting("fuel.biomass.biogas")),
							1
							)
					);
		}

		Fluid water = net.minecraft.world.level.material.Fluids.WATER;
		FuelManager.bronzeEngineFuel.put(
				water,
				new EngineBronzeFuel(
						water,
						Constants.ENGINE_FUEL_VALUE_WATER,
						Constants.ENGINE_CYCLE_DURATION_WATER,
						3
						)
				);

		Fluid milk = Fluids.MILK.getFluid();
		if (milk != null) {
			FuelManager.bronzeEngineFuel.put(
					milk,
					new EngineBronzeFuel(
							milk,
							Constants.ENGINE_FUEL_VALUE_MILK,
							Constants.ENGINE_CYCLE_DURATION_MILK,
							3
							)
					);
		}

		Fluid seedOil = Fluids.SEED_OIL.getFluid();
		if (seedOil != null) {
			FuelManager.bronzeEngineFuel.put(
					seedOil,
					new EngineBronzeFuel(
							seedOil,
							Constants.ENGINE_FUEL_VALUE_SEED_OIL,
							Constants.ENGINE_CYCLE_DURATION_SEED_OIL,
							1
							)
					);
		}

		Fluid honey = Fluids.FOR_HONEY.getFluid();
		if (honey != null) {
			FuelManager.bronzeEngineFuel.put(
					honey,
					new EngineBronzeFuel(
							honey,
							Constants.ENGINE_FUEL_VALUE_HONEY,
							Constants.ENGINE_CYCLE_DURATION_HONEY,
							1
							)
					);
		}
		
		// Arboriculture fluids
		FluidStack sapStack = ArboricultureLiquid.Sap.get(1);

		if (!sapStack.isEmpty()) {
		    Fluid sap = sapStack.getFluid();

		    FuelManager.bronzeEngineFuel.put(
		            sap,
		            new EngineBronzeFuel(
		                    sap,
		                    20,
		                    10000,
		                    1
		            )
		    );
		}

		FluidStack resinStack = ArboricultureLiquid.Resin.get(1);

		if (!resinStack.isEmpty()) {
		    Fluid resin = resinStack.getFluid();

		    FuelManager.bronzeEngineFuel.put(
		            resin,
		            new EngineBronzeFuel(
		                    resin,
		                    30,
		                    10000,
		                    1
		            )
		    );
		}

	}

	private static FluidEntry register(
			String name,
			int red,
			int green,
			int blue,
			int density,
			int viscosity,
			int temperature,
			int flammability,
			boolean flammable) {

		FluidEntry entry = new FluidEntry(
				name,
				red,
				green,
				blue,
				density,
				viscosity,
				temperature,
				flammability,
				flammable);

		ENTRIES.put(name, entry);
		return entry;
	}

	public static FluidEntry get(String name) {
		return ENTRIES.get(name);
	}

	public static Map<String, FluidEntry> getEntries() {
		return Map.copyOf(ENTRIES);
	}
	
	public static void registerDefinition(
	        dragonshoard.arboretum.core.fluids.FluidType definition) {

	    ResourceLocation id = ResourceLocation.tryParse(
	            definition.getIdentifier()
	    );

	    if (id == null || !MOD_ID.equals(id.getNamespace())) {
	        throw new IllegalArgumentException(
	                "Invalid Forestry fluid identifier: "
	                        + definition.getIdentifier()
	        );
	    }

	    if (DEFINITION_FLUIDS.containsKey(id)) {
	        return;
	    }

	    String path = id.getPath();
	    String registryName = path.replace('.', '_').replace('/', '_');

	    DefinitionReferences references = new DefinitionReferences();

	    RegistryObject<FluidType> forgeType = FLUID_TYPES.register(
	            path,
	            () -> new FluidType(
	                    FluidType.Properties.create()
	                            .density(1000)
	                            .viscosity(1000)
	                            .temperature(300)
	            ) {
	                @Override
	                public void initializeClient(
	                        Consumer<IClientFluidTypeExtensions> consumer) {

	                    consumer.accept(new IClientFluidTypeExtensions() {
	                        @Override
	                        public ResourceLocation getStillTexture() {
	                            return definition.getStill();
	                        }

	                        @Override
	                        public ResourceLocation getFlowingTexture() {
	                            return definition.getFlowing();
	                        }

	                        @Override
	                        public int getTintColor() {
	                            return definition.getColor() | 0xFF000000;
	                        }
	                    });
	                }
	            }
	    );

	    references.source = FLUIDS.register(
	            path,
	            () -> new ForgeFlowingFluid.Source(
	                    createDefinitionFluidProperties(
	                            forgeType,
	                            references
	                    )
	            )
	    );

	    references.flowing = FLUIDS.register(
	            "flowing_" + registryName,
	            () -> new ForgeFlowingFluid.Flowing(
	                    createDefinitionFluidProperties(
	                            forgeType,
	                            references
	                    )
	            )
	    );

	    references.block = BLOCKS.register(
	            registryName,
	            () -> new BlockForestryFluid(
	                    references.source,
	                    BlockBehaviour.Properties.of()
	                            .noCollission()
	                            .strength(100.0F)
	                            .replaceable()
	                            .randomTicks(),
	                    definition
	            )
	    );

	    references.bucket = ITEMS.register(
	            registryName + "_bucket",
	            () -> new BucketItem(
	                    references.source,
	                    new Item.Properties()
	                            .craftRemainder(Items.BUCKET)
	                            .stacksTo(1)
	            )
	    );

	    definition.setRegisteredFluid(references.source);
	    DEFINITION_FLUIDS.put(id, references.source);
	    DEFINITION_TYPES.put(id, definition);
	}
	
	public static void registerDefinitions() {
	    // Core fluids.
	    registerDefinitions(ArboricultureLiquid.values());

	    // Beverage fluids.
	    registerDefinitions(Juice.values());
	    registerDefinitions(Alcohol.values());
	    registerDefinitions(Spirit.values());
	    registerDefinitions(Liqueur.values());
	    registerDefinitions(MiscFluid.values());

	    // Genetics fluids.
	    registerDefinitions(GeneticLiquid.values());
	}

	private static void registerDefinitions(
	        IFluidDefinition[] definitions) {

	    for (IFluidDefinition definition : definitions) {
	        if (definition != null) {
	            registerDefinition(definition.getType());
	        }
	    }
	}
	
	private static ForgeFlowingFluid.Properties createDefinitionFluidProperties(
	        RegistryObject<FluidType> type,
	        DefinitionReferences references) {

	    return new ForgeFlowingFluid.Properties(
	            type,
	            references.source,
	            references.flowing
	    )
	            .block(references.block)
	            .bucket(references.bucket);
	}

	public static final class FluidEntry {

		public final String name;
		public final int red;
		public final int green;
		public final int blue;
		public final int density;
		public final int viscosity;
		public final int temperature;
		public final int flammability;
		public final boolean flammable;

		public final RegistryObject<FluidType> type;
		public final RegistryObject<FlowingFluid> source;
		public final RegistryObject<FlowingFluid> flowing;
		public final RegistryObject<LiquidBlock> block;
		public final RegistryObject<Item> bucket;

		private FluidEntry(
				String name,
				int red,
				int green,
				int blue,
				int density,
				int viscosity,
				int temperature,
				int flammability,
				boolean flammable) {

			this.name = name;
			this.red = red;
			this.green = green;
			this.blue = blue;
			this.density = density;
			this.viscosity = viscosity;
			this.temperature = temperature;
			this.flammability = flammability;
			this.flammable = flammable;

			this.type = FLUID_TYPES.register(name, () ->
			new FluidType(
					FluidType.Properties.create()
					.density(this.density)
					.viscosity(this.viscosity)
					.temperature(this.temperature)) {
				@Override
				public void initializeClient(
						Consumer<IClientFluidTypeExtensions> consumer
						) {
					ResourceLocation stillTexture = new ResourceLocation(
					        Constants.ASSETS,
					        "block/liquid/" + FluidEntry.this.name + "_still"
					);

					// Forestry currently supplies still sprites only.
					consumer.accept(new IClientFluidTypeExtensions() {
						@Override
						public ResourceLocation getStillTexture() {
							return stillTexture;
						}

						@Override
						public ResourceLocation getFlowingTexture() {
							return stillTexture;
						}

						@Override
						public int getTintColor() {
							return FluidEntry.this.getColor() | 0xFF000000;
						}
					});
				}
			});

			this.source = FLUIDS.register(name, () ->
			new ForgeFlowingFluid.Source(createFluidProperties()));

			this.flowing = FLUIDS.register(
					"flowing_" + name.replace('.', '_'),
					() -> new ForgeFlowingFluid.Flowing(createFluidProperties()));

			this.block = BLOCKS.register(name.replace('.', '_'), () ->
			new BlockForestryFluid(
					this.source,
					BlockBehaviour.Properties.of()
					.noCollission()
					.strength(100.0F)
					.replaceable()
					.randomTicks(),
					this.flammable,
					this.flammability));

			this.bucket = ITEMS.register(name.replace('.', '_') + "_bucket", () ->
			new BucketItem(
					this.source,
					new Item.Properties()
					.craftRemainder(Items.BUCKET)
					.stacksTo(1)));
		}

		private ForgeFlowingFluid.Properties createFluidProperties() {
			return new ForgeFlowingFluid.Properties(
					this.type,
					this.source,
					this.flowing)
					.bucket(this.bucket)
					.block(this.block);
		}

		public int getColor() {
			return (this.red << 16) | (this.green << 8) | this.blue;
		}
	}
	
	private static final class DefinitionReferences {
	    private RegistryObject<FlowingFluid> source;
	    private RegistryObject<FlowingFluid> flowing;
	    private RegistryObject<LiquidBlock> block;
	    private RegistryObject<Item> bucket;
	}
	
	/** Returns all dynamically registered Forestry fluid definitions. */
	public static java.util.List<dragonshoard.arboretum.core.fluids.FluidType>
	getRegisteredDefinitions() {
		return java.util.List.copyOf(DEFINITION_TYPES.values());
	}

	public static dragonshoard.arboretum.core.fluids.FluidType
    getDefinition(Fluid fluid) {

for (dragonshoard.arboretum.core.fluids.FluidType definition
        : DEFINITION_TYPES.values()) {

    if (definition.getFluid() == fluid) {
        return definition;
    }
}

return null;
}

}
