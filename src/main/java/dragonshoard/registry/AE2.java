package dragonshoard.registry;

import appeng.api.upgrades.Upgrades;
import appeng.block.AEBaseEntityBlock;
import appeng.core.definitions.AEItems;
import appeng.menu.SlotSemantic;
import appeng.menu.SlotSemantics;
import dragonshoard.DragonsHoard;
import dragonshoard.ae2.block.BlockAdvancedInscriber;
import dragonshoard.ae2.block.BlockCrystalGrowth;
import dragonshoard.ae2.client.AE2Client;
import dragonshoard.ae2.entity.BEAdvancedInscriber;
import dragonshoard.ae2.entity.BECrystalGrowth;
import dragonshoard.ae2.recipe.CrystalGrowthRecipe;
import dragonshoard.ae2.recipe.CrystalGrowthRecipeSerializer;
import dragonshoard.ae2solar.AE2SolarBlock;
import dragonshoard.ae2solar.AE2SolarBlockEntity;
import dragonshoard.ae2solar.AE2SolarBlockItem;
import dragonshoard.ae2solar.AE2SolarTier;
import dragonshoard.ae2solar.gui.SolarPanelMenu;
import dragonshoard.ae2.gui.advancedInscriber.AdvancedInscriberMenu;
import dragonshoard.ae2.gui.crystalGrowth.CrystalGrowthMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class AE2 {

	public static final DeferredRegister<Block> BLOCKS =
			DeferredRegister.create(
					ForgeRegistries.BLOCKS,
					DragonsHoard.MOD_ID
					);

	public static final DeferredRegister<Item> ITEMS =
			DeferredRegister.create(
					ForgeRegistries.ITEMS,
					DragonsHoard.MOD_ID
					);

	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(
					ForgeRegistries.BLOCK_ENTITY_TYPES,
					DragonsHoard.MOD_ID
					);

	public static final DeferredRegister<MenuType<?>> MENUS =
			DeferredRegister.create(
					Registries.MENU,
					DragonsHoard.MOD_ID
					);

	public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
			DeferredRegister.create(
					ForgeRegistries.RECIPE_TYPES,
					DragonsHoard.MOD_ID
					);

	public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
			DeferredRegister.create(
					ForgeRegistries.RECIPE_SERIALIZERS,
					DragonsHoard.MOD_ID
					);


	public static final RegistryObject<MenuType<SolarPanelMenu>>
	SOLAR_PANEL_MENU =
	MENUS.register(
			"solar_panel",
			() -> IForgeMenuType.create(SolarPanelMenu::new)
			);

	// Advanced Inscriber
	public static final RegistryObject<BlockAdvancedInscriber>
	ADVANCED_INSCRIBER =
	BLOCKS.register(
			"advanced_inscriber",
			() -> new BlockAdvancedInscriber(
					Block.Properties.copy(Blocks.IRON_BLOCK)
					.destroyTime(4.0F)
					.noOcclusion()
					)
			);

	public static final RegistryObject<Item> ADVANCED_INSCRIBER_ITEM =
			ITEMS.register(
					"advanced_inscriber",
					() -> new appeng.block.AEBaseBlockItem(
							ADVANCED_INSCRIBER.get(),
							new Item.Properties()
							)
					);

	public static final RegistryObject<BlockEntityType<BEAdvancedInscriber>>
	ADVANCED_INSCRIBER_BE =
	BLOCK_ENTITIES.register(
			"advanced_inscriber_be",
			() -> BlockEntityType.Builder.of(
					BEAdvancedInscriber::new,
					ADVANCED_INSCRIBER.get()
					).build(null)
			);

	public static final RegistryObject<MenuType<AdvancedInscriberMenu>>
	ADVANCED_INSCRIBER_MENU =
	MENUS.register(
			"advanced_inscriber",
			() -> AdvancedInscriberMenu.ADVANCED_INSCRIBER_SHT
			);

	// Crystal Growth
	public static final RegistryObject<BlockCrystalGrowth>
	CRYSTAL_GROWTH =
	BLOCKS.register(
			"crystal_growth",
			() -> new BlockCrystalGrowth(
					Block.Properties.copy(Blocks.IRON_BLOCK)
					.destroyTime(4.0F)
					)
			);

	public static final RegistryObject<Item> CRYSTAL_GROWTH_ITEM =
			ITEMS.register(
					"crystal_growth",
					() -> new appeng.block.AEBaseBlockItem(
							CRYSTAL_GROWTH.get(),
							new Item.Properties()
							)
					);

	public static final RegistryObject<BlockEntityType<BECrystalGrowth>>
	CRYSTAL_GROWTH_BE =
	BLOCK_ENTITIES.register(
			"crystal_growth_be",
			() -> BlockEntityType.Builder.of(
					BECrystalGrowth::new,
					CRYSTAL_GROWTH.get()
					).build(null)
			);

	public static final SlotSemantic CG_SEMANTIC =
			SlotSemantics.register(
					"DRAGONSHOARD_CRYSTAL_GROWTH",
					false
					);

	public static final RegistryObject<MenuType<CrystalGrowthMenu>>
	CRYSTAL_GROWTH_MENU =
	MENUS.register(
			"crystal_growth",
			() -> CrystalGrowthMenu.CRYSTAL_GROWTH_SHT
			);

	public static final RegistryObject<RecipeType<CrystalGrowthRecipe>>
	CRYSTAL_GROWTH_RECIPE_TYPE =
	RECIPE_TYPES.register(
			"crystal_growth_chamber",
			() -> new RecipeType<CrystalGrowthRecipe>() {}
			);

	public static final RegistryObject<RecipeSerializer<CrystalGrowthRecipe>>
	CRYSTAL_GROWTH_RECIPE_SERIALIZER =
	RECIPE_SERIALIZERS.register(
			"crystal_growth_chamber",
			() -> CrystalGrowthRecipeSerializer.INSTANCE
			);


	// Basic Solar Panel
	public static final RegistryObject<Block> BASIC_SOLAR_PANEL =
			block("basic_solar_panel");

	public static final RegistryObject<BlockEntityType<AE2SolarBlockEntity>>
	BE_BASIC_SOLAR_PANEL =
	be("basic_solar_panel", BASIC_SOLAR_PANEL,
			AE2::createBasicSolarPanel);


	// Advanced Solar Panel
	public static final RegistryObject<Block> ADVANCED_SOLAR_PANEL =
			block("advanced_solar_panel");

	public static final RegistryObject<BlockEntityType<AE2SolarBlockEntity>>
	BE_ADVANCED_SOLAR_PANEL =
	be("advanced_solar_panel", ADVANCED_SOLAR_PANEL,
			AE2::createAdvancedSolarPanel);


	// Hybrid Solar Panel
	public static final RegistryObject<Block> HYBRID_SOLAR_PANEL =
			block("hybrid_solar_panel");

	public static final RegistryObject<BlockEntityType<AE2SolarBlockEntity>>
	BE_HYBRID_SOLAR_PANEL =
	be("hybrid_solar_panel", HYBRID_SOLAR_PANEL,
			AE2::createHybridSolarPanel);


	// Ultimate Hybrid Solar Panel
	public static final RegistryObject<Block> ULTIMATE_SOLAR_PANEL =
			block("ultimate_solar_panel");

	public static final RegistryObject<BlockEntityType<AE2SolarBlockEntity>>
	BE_ULTIMATE_SOLAR_PANEL =
	be("ultimate_solar_panel", ULTIMATE_SOLAR_PANEL,
			AE2::createUltimateSolarPanel);


	// Quantum Solar Panel
	public static final RegistryObject<Block> QUANTUM_SOLAR_PANEL =
			block("quantum_solar_panel");

	public static final RegistryObject<BlockEntityType<AE2SolarBlockEntity>>
	BE_QUANTUM_SOLAR_PANEL =
	be("quantum_solar_panel", QUANTUM_SOLAR_PANEL,
			AE2::createQuantumSolarPanel);


	//Solar Panel Items
	public static final RegistryObject<Item> ITEM_BASIC_SOLAR_PANEL =
			solarPanelItem("basic_solar_panel", BASIC_SOLAR_PANEL, AE2SolarTier.BASIC);

	public static final RegistryObject<Item> ITEM_ADVANCED_SOLAR_PANEL =
			solarPanelItem("advanced_solar_panel", ADVANCED_SOLAR_PANEL, AE2SolarTier.ADVANCED);

	public static final RegistryObject<Item> ITEM_HYBRID_SOLAR_PANEL =
			solarPanelItem("hybrid_solar_panel", HYBRID_SOLAR_PANEL, AE2SolarTier.HYBRID);

	public static final RegistryObject<Item> ITEM_ULTIMATE_SOLAR_PANEL =
			solarPanelItem("ultimate_solar_panel", ULTIMATE_SOLAR_PANEL, AE2SolarTier.ULTIMATE);

	public static final RegistryObject<Item> ITEM_QUANTUM_SOLAR_PANEL =
			solarPanelItem("quantum_solar_panel", QUANTUM_SOLAR_PANEL, AE2SolarTier.QUANTUM);

	public static void register(IEventBus modEventBus) {
		BLOCKS.register(modEventBus);
		ITEMS.register(modEventBus);
		BLOCK_ENTITIES.register(modEventBus);
		MENUS.register(modEventBus);
		RECIPE_TYPES.register(modEventBus);
		RECIPE_SERIALIZERS.register(modEventBus);
		AE2CreativeTabs.register(modEventBus);

		modEventBus.addListener(AE2::commonSetup);
		DistExecutor.safeRunWhenOn(
				Dist.CLIENT,
				() -> AE2Client::register
				);
	}

	private static void commonSetup(final FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			ADVANCED_INSCRIBER.get().setBlockEntity(
					BEAdvancedInscriber.class,
					ADVANCED_INSCRIBER_BE.get(),
					null,
					null
					);

			CRYSTAL_GROWTH.get().setBlockEntity(
					BECrystalGrowth.class,
					CRYSTAL_GROWTH_BE.get(),
					null,
					null
					);

			Upgrades.add(
					AEItems.SPEED_CARD,
					ADVANCED_INSCRIBER.get(),
					5
					);

			Upgrades.add(
					AEItems.SPEED_CARD,
					CRYSTAL_GROWTH.get(),
					3
					);
			configureBlock(
					BASIC_SOLAR_PANEL,
					AE2SolarBlockEntity.class,
					BE_BASIC_SOLAR_PANEL
					);

			configureBlock(
					ADVANCED_SOLAR_PANEL,
					AE2SolarBlockEntity.class,
					BE_ADVANCED_SOLAR_PANEL
					);

			configureBlock(
					HYBRID_SOLAR_PANEL,
					AE2SolarBlockEntity.class,
					BE_HYBRID_SOLAR_PANEL
					);

			configureBlock(
					ULTIMATE_SOLAR_PANEL,
					AE2SolarBlockEntity.class,
					BE_ULTIMATE_SOLAR_PANEL
					);

			configureBlock(
					QUANTUM_SOLAR_PANEL,
					AE2SolarBlockEntity.class,
					BE_QUANTUM_SOLAR_PANEL
					);
		});
	}

	private static BlockBehaviour.Properties machineProps() {
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_LIGHT_GRAY)
				.strength(3.0F, 15.0F)
				.requiresCorrectToolForDrops()
				.sound(SoundType.METAL);
	}

	private static RegistryObject<Block> block(String name) {
		return BLOCKS.register(
				name,
				() -> new AE2SolarBlock(machineProps())
				);
	}

	private static <T extends BlockEntity>
	RegistryObject<BlockEntityType<T>> be(
			String name,
			RegistryObject<Block> block,
			BlockEntityType.BlockEntitySupplier<T> factory) {

		return BLOCK_ENTITIES.register(
				name,
				() -> BlockEntityType.Builder
				.of(factory, block.get())
				.build(null)
				);
	}

	private static RegistryObject<Item> solarPanelItem(
			String name,
			RegistryObject<Block> block,
			AE2SolarTier type) {

		return ITEMS.register(
				name,
				() -> new AE2SolarBlockItem(block.get(), type)
				);
	}

	private static AE2SolarBlockEntity createBasicSolarPanel(
			net.minecraft.core.BlockPos pos,
			net.minecraft.world.level.block.state.BlockState state) {

		return new AE2SolarBlockEntity(
				BE_BASIC_SOLAR_PANEL.get(),
				pos,
				state,
				AE2SolarTier.BASIC
				);
	}

	private static AE2SolarBlockEntity createAdvancedSolarPanel(
			net.minecraft.core.BlockPos pos,
			net.minecraft.world.level.block.state.BlockState state) {

		return new AE2SolarBlockEntity(
				BE_ADVANCED_SOLAR_PANEL.get(),
				pos,
				state,
				AE2SolarTier.ADVANCED
				);
	}

	private static AE2SolarBlockEntity createHybridSolarPanel(
			net.minecraft.core.BlockPos pos,
			net.minecraft.world.level.block.state.BlockState state) {

		return new AE2SolarBlockEntity(
				BE_HYBRID_SOLAR_PANEL.get(),
				pos,
				state,
				AE2SolarTier.HYBRID
				);
	}

	private static AE2SolarBlockEntity createUltimateSolarPanel(
			net.minecraft.core.BlockPos pos,
			net.minecraft.world.level.block.state.BlockState state) {

		return new AE2SolarBlockEntity(
				BE_ULTIMATE_SOLAR_PANEL.get(),
				pos,
				state,
				AE2SolarTier.ULTIMATE
				);
	}

	private static AE2SolarBlockEntity createQuantumSolarPanel(
			net.minecraft.core.BlockPos pos,
			net.minecraft.world.level.block.state.BlockState state) {

		return new AE2SolarBlockEntity(
				BE_QUANTUM_SOLAR_PANEL.get(),
				pos,
				state,
				AE2SolarTier.QUANTUM
				);
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static <T extends BlockEntity> void configureBlock(
			RegistryObject<Block> block,
			Class<T> entityClass,
			RegistryObject<BlockEntityType<T>> entityType) {

		((AEBaseEntityBlock) block.get()).setBlockEntity(
				entityClass,
				entityType.get(),
				null,
				null
				);
	}

}
