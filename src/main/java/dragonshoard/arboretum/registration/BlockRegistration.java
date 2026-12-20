
package dragonshoard.arboretum.registration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;

import dragonshoard.arboretum.api.arboriculture.EnumForestryWoodType;
import dragonshoard.arboretum.api.arboriculture.EnumVanillaWoodType;
import dragonshoard.arboretum.api.arboriculture.IAlleleFruit;
import dragonshoard.arboretum.api.botany.gardening.EnumSoilType;
import dragonshoard.arboretum.api.genetics.AlleleRegisterEvent;
import dragonshoard.arboretum.apiculture.blocks.BlockAlveary;
import dragonshoard.arboretum.apiculture.blocks.BlockAlvearyType;
import dragonshoard.arboretum.apiculture.blocks.BlockApiculture;
import dragonshoard.arboretum.apiculture.blocks.BlockBeeHives;
import dragonshoard.arboretum.apiculture.blocks.BlockCandle;
import dragonshoard.arboretum.apiculture.blocks.BlockEctoplasm;
import dragonshoard.arboretum.apiculture.blocks.BlockHoneyComb;
import dragonshoard.arboretum.apiculture.blocks.BlockStump;
import dragonshoard.arboretum.apiculture.blocks.BlockTypeApiculture;
import dragonshoard.arboretum.apiculture.blocks.BlockTypeApicultureTesr;
import dragonshoard.arboretum.apiculture.items.ItemBlockCandle;
import dragonshoard.arboretum.arboriculture.IWoodTyped;
import dragonshoard.arboretum.arboriculture.blocks.BlockArbDoor;
import dragonshoard.arboretum.arboriculture.blocks.BlockArbFence;
import dragonshoard.arboretum.arboriculture.blocks.BlockArbLog;
import dragonshoard.arboretum.arboriculture.blocks.BlockArbPlanks;
import dragonshoard.arboretum.arboriculture.blocks.BlockArbSlab;
import dragonshoard.arboretum.arboriculture.blocks.BlockArboriculture;
import dragonshoard.arboretum.arboriculture.blocks.BlockAsh;
import dragonshoard.arboretum.arboriculture.blocks.BlockCharcoal;
import dragonshoard.arboretum.arboriculture.blocks.BlockDecorativeLeaves;
import dragonshoard.arboretum.arboriculture.blocks.BlockDecorativeWoodPile;
import dragonshoard.arboretum.arboriculture.blocks.BlockDefaultLeaves;
import dragonshoard.arboretum.arboriculture.blocks.BlockDefaultLeavesFruit;
import dragonshoard.arboretum.arboriculture.blocks.BlockFireproofVanillaFence;
import dragonshoard.arboretum.arboriculture.blocks.BlockFireproofVanillaLog;
import dragonshoard.arboretum.arboriculture.blocks.BlockFireproofVanillaPlanks;
import dragonshoard.arboretum.arboriculture.blocks.BlockFireproofVanillaSlab;
import dragonshoard.arboretum.arboriculture.blocks.BlockForestryFenceGate;
import dragonshoard.arboretum.arboriculture.blocks.BlockForestryLeaves;
import dragonshoard.arboretum.arboriculture.blocks.BlockForestrySlab;
import dragonshoard.arboretum.arboriculture.blocks.BlockForestryStairs;
import dragonshoard.arboretum.arboriculture.blocks.BlockFruitPod;
import dragonshoard.arboretum.arboriculture.blocks.BlockLoam;
import dragonshoard.arboretum.arboriculture.blocks.BlockSapling;
import dragonshoard.arboretum.arboriculture.blocks.BlockShrubLog;
import dragonshoard.arboretum.arboriculture.blocks.BlockTypeArboricultureTesr;
import dragonshoard.arboretum.arboriculture.blocks.BlockWoodPile;
import dragonshoard.arboretum.arboriculture.blocks.PropertyTreeType;
import dragonshoard.arboretum.arboriculture.blocks.PropertyTreeTypeFruit;
import dragonshoard.arboretum.arboriculture.genetics.TreeDefinition;
import dragonshoard.arboretum.arboriculture.genetics.alleles.AlleleFruits;
import dragonshoard.arboretum.arboriculture.items.ItemBlockDecorativeLeaves;
import dragonshoard.arboretum.arboriculture.items.ItemBlockLeaves;
import dragonshoard.arboretum.arboriculture.items.ItemBlockWood;
import dragonshoard.arboretum.arboriculture.items.ItemBlockWoodDoor;
import dragonshoard.arboretum.arboriculture.items.ItemBlockWoodSlab;
import dragonshoard.arboretum.botany.blocks.BlockCeramic;
import dragonshoard.arboretum.botany.blocks.BlockCeramicBrick;
import dragonshoard.arboretum.botany.blocks.BlockCeramicPatterned;
import dragonshoard.arboretum.botany.blocks.BlockFlower;
import dragonshoard.arboretum.botany.blocks.BlockPlant;
import dragonshoard.arboretum.botany.blocks.BlockSoil;
import dragonshoard.arboretum.botany.blocks.BlockStainedGlass;
import dragonshoard.arboretum.botany.items.ItemSoil;
import dragonshoard.arboretum.botany.items.ItemWeed;
import dragonshoard.arboretum.climatology.blocks.BlockHabitatFormer;
import dragonshoard.arboretum.core.blocks.BlockAshBrick;
import dragonshoard.arboretum.core.blocks.BlockAshStairs;
import dragonshoard.arboretum.core.blocks.BlockBase;
import dragonshoard.arboretum.core.blocks.BlockBogEarth;
import dragonshoard.arboretum.core.blocks.BlockCore;
import dragonshoard.arboretum.core.blocks.BlockHumus;
import dragonshoard.arboretum.core.blocks.BlockResourceOre;
import dragonshoard.arboretum.core.blocks.BlockResourceStorage;
import dragonshoard.arboretum.core.blocks.BlockTypeCoreTesr;
import dragonshoard.arboretum.core.blocks.EnumResourceType;
import dragonshoard.arboretum.core.blocks.ItemMetadata;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.items.ItemBlockForestry;
import dragonshoard.arboretum.core.items.ItemBlockNBT;
import dragonshoard.arboretum.core.items.ItemBlockTesr;
import dragonshoard.arboretum.database.blocks.BlockDatabase;
import dragonshoard.arboretum.database.blocks.BlockTypeDatabase;
import dragonshoard.arboretum.decor.multifence.BlockMultiFence;
import dragonshoard.arboretum.design.blocks.BlockCarpentry;
import dragonshoard.arboretum.design.blocks.BlockCarpentryPanel;
import dragonshoard.arboretum.design.blocks.BlockStainedDesign;
import dragonshoard.arboretum.energy.blocks.BlockEngine;
import dragonshoard.arboretum.energy.blocks.BlockTypeEngine;
import dragonshoard.arboretum.factory.blocks.BlockFactoryPlain;
import dragonshoard.arboretum.factory.blocks.BlockFactoryTESR;
import dragonshoard.arboretum.factory.blocks.BlockTypeFactoryPlain;
import dragonshoard.arboretum.factory.blocks.BlockTypeFactoryTesr;
import dragonshoard.arboretum.farming.blocks.BlockFarm;
import dragonshoard.arboretum.farming.blocks.BlockHops;
import dragonshoard.arboretum.farming.blocks.BlockMushroom;
import dragonshoard.arboretum.farming.items.ItemBlockFarm;
import dragonshoard.arboretum.lepidopterology.blocks.BlockCocoon;
import dragonshoard.arboretum.lepidopterology.blocks.BlockLepidopterology;
import dragonshoard.arboretum.lepidopterology.blocks.BlockSolidCocoon;
import dragonshoard.arboretum.lepidopterology.blocks.BlockTypeLepidopterologyTesr;
import dragonshoard.arboretum.sorting.blocks.BlockGeneticFilter;
import dragonshoard.arboretum.worktable.blocks.BlockWorktable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.common.MinecraftForge;



public final class BlockRegistration {

	public static final String MOD_ID = Constants.ASSETS;
	
	private static final EnumForestryWoodType[] LOG_VALUES =
	        Arrays.stream(EnumForestryWoodType.VALUES)
	                .filter(wood -> wood != EnumForestryWoodType.SHRUB_LOG)
	                .toArray(EnumForestryWoodType[]::new);

	public static final DeferredRegister<Block> BLOCKS =
			DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);

	/* =========================================================
	 * Apiculture
	 * ========================================================= */

	private static final Supplier<BlockHoneyComb[]> BEE_COMBS =
	        memoize(BlockHoneyComb::create);

			private static final Map<BlockAlvearyType, Supplier<BlockAlveary>> ALVEARY_BLOCKS =
					createAlvearySuppliers();

			private static Map<BlockAlvearyType, Supplier<BlockAlveary>> createAlvearySuppliers() {
				Map<BlockAlvearyType, Supplier<BlockAlveary>> blocks =
						new java.util.EnumMap<>(BlockAlvearyType.class);

				for (BlockAlvearyType type : BlockAlvearyType.VALUES) {
					blocks.put(type, () -> new BlockAlveary() {
						@Override
						public BlockAlvearyType getAlvearyType() {
							return type;
						}
					});
				}

				return blocks;
			}

			public static final RegistryObject<BlockApiculture> APIARY =
					registerApicultureBlock("apiary",
							() -> new BlockApiculture(BlockTypeApiculture.APIARY),
							block -> new ItemBlockForestry<>(block));

			public static final RegistryObject<BlockApiculture> BEE_HOUSE =
					registerApicultureBlock("bee_house",
							() -> new BlockApiculture(BlockTypeApiculture.BEE_HOUSE),
							block -> new ItemBlockForestry<>(block));

			public static final RegistryObject<BlockBase<BlockTypeApicultureTesr>> BEE_CHEST =
					registerApicultureBlock("bee_chest",
							() -> new BlockBase<>(BlockTypeApicultureTesr.APIARIST_CHEST),
							block -> new ItemBlockForestry<>(block));

			public static final RegistryObject<BlockBeeHives> BEEHIVES =
					registerApicultureBlock("beehives", BlockBeeHives::new,
							block -> new ItemBlockForestry<>(block));
			
			public static final RegistryObject<BlockEctoplasm> ECTOPLASM =
			        registerApicultureBlock("ectoplasm", BlockEctoplasm::new,
			                block -> new ItemBlockForestry<>(block));

			public static final RegistryObject<BlockCandle> CANDLE =
					registerApicultureBlock("candle", BlockCandle::new,
							ItemBlockCandle::new);

			public static final RegistryObject<BlockStump> STUMP =
					registerApicultureBlock("stump", BlockStump::new,
							block -> new ItemBlockForestry<>(block));

			public static final RegistryObject<BlockHoneyComb> BEE_COMBS_0 =
					registerApicultureBlock("bee_combs_0", () -> BEE_COMBS.get()[0],
							block -> new ItemBlockForestry<>(block));

			public static final RegistryObject<BlockHoneyComb> BEE_COMBS_1 =
					registerApicultureBlock("bee_combs_1", () -> BEE_COMBS.get()[1],
							block -> new ItemBlockForestry<>(block));

			public static final RegistryObject<BlockAlveary> ALVEARY_PLAIN =
					registerAlveary(BlockAlvearyType.PLAIN);

			public static final RegistryObject<BlockAlveary> ALVEARY_SWARMER =
					registerAlveary(BlockAlvearyType.SWARMER);

			public static final RegistryObject<BlockAlveary> ALVEARY_FAN =
					registerAlveary(BlockAlvearyType.FAN);

			public static final RegistryObject<BlockAlveary> ALVEARY_HEATER =
					registerAlveary(BlockAlvearyType.HEATER);

			public static final RegistryObject<BlockAlveary> ALVEARY_HYGRO =
					registerAlveary(BlockAlvearyType.HYGRO);

			public static final RegistryObject<BlockAlveary> ALVEARY_STABILISER =
					registerAlveary(BlockAlvearyType.STABILISER);

			public static final RegistryObject<BlockAlveary> ALVEARY_SIEVE =
					registerAlveary(BlockAlvearyType.SIEVE);
			public static final RegistryObject<BlockAlveary> ALVEARY_MUTATOR =
			        registerAlveary(BlockAlvearyType.MUTATOR);

			public static final RegistryObject<BlockAlveary> ALVEARY_FRAME =
			        registerAlveary(BlockAlvearyType.FRAME);

			public static final RegistryObject<BlockAlveary> ALVEARY_RAIN_SHIELD =
			        registerAlveary(BlockAlvearyType.RAIN_SHIELD);

			public static final RegistryObject<BlockAlveary> ALVEARY_LIGHTING =
			        registerAlveary(BlockAlvearyType.LIGHTING);

			public static final RegistryObject<BlockAlveary> ALVEARY_STIMULATOR =
			        registerAlveary(BlockAlvearyType.STIMULATOR);

			public static final RegistryObject<BlockAlveary> ALVEARY_HATCHERY =
			        registerAlveary(BlockAlvearyType.HATCHERY);

			public static final RegistryObject<BlockAlveary> ALVEARY_TRANSMISSION =
			        registerAlveary(BlockAlvearyType.TRANSMISSION);
			

			/* =========================================================
			 * Arboriculture: Logs
			 * ========================================================= */

			public static final List<RegistryObject<BlockArbLog>> LOGS =
					registerIndividualWoodBlocks(
							() -> BlockArbLog.createIndividual(false),
							LOG_VALUES,
							wood -> wood + "_log",
							ItemBlockWood::new
							);

			public static final List<RegistryObject<BlockArbLog>> LOGS_FIREPROOF =
					registerIndividualWoodBlocks(
							() -> BlockArbLog.createIndividual(true),
							LOG_VALUES,
							wood -> wood + "_fireproof_log",
							ItemBlockWood::new
							);
			public static final RegistryObject<BlockShrubLog> SHRUB_LOG =
			        registerArboricultureBlock(
			                "shrub_log",
			                BlockShrubLog::new,
			                ItemBlockWood::new
			        );

			public static final List<RegistryObject<BlockFireproofVanillaLog>> LOGS_VANILLA_FIREPROOF =
					registerIndividualWoodBlocks(
							BlockFireproofVanillaLog::createIndividual,
							EnumVanillaWoodType.VALUES,
							wood -> wood + "_vanilla_fireproof_log",
							ItemBlockWood::new
							);

			/* =========================================================
			 * Arboriculture: Planks
			 * ========================================================= */

			public static final List<RegistryObject<BlockArbPlanks>> PLANKS =
			        registerIndividualWoodBlocks(
			                () -> BlockArbPlanks.createIndividual(
			                        false, EnumForestryWoodType.PRODUCT_VALUES),
			                EnumForestryWoodType.PRODUCT_VALUES,
			                wood -> wood + "_planks",
			                ItemBlockWood::new
			        );

			public static final List<RegistryObject<BlockArbPlanks>> PLANKS_FIREPROOF =
			        registerIndividualWoodBlocks(
			                () -> BlockArbPlanks.createIndividual(
			                        true, EnumForestryWoodType.PRODUCT_VALUES),
			                EnumForestryWoodType.PRODUCT_VALUES,
			                wood -> wood + "_fireproof_planks",
			                ItemBlockWood::new
			        );

			public static final List<RegistryObject<BlockFireproofVanillaPlanks>> PLANKS_VANILLA_FIREPROOF =
					registerIndividualWoodBlocks(
							BlockFireproofVanillaPlanks::createIndividual,
							EnumVanillaWoodType.VALUES,
							wood -> wood + "_vanilla_fireproof_planks",
							ItemBlockWood::new
							);

			/* =========================================================
			 * Arboriculture: Slabs
			 * ========================================================= */

			public static final List<RegistryObject<BlockArbSlab>> SLABS = new ArrayList<>();
            public static final List<RegistryObject<BlockArbSlab>> SLABS_DOUBLE = new ArrayList<>();
            public static final List<RegistryObject<BlockArbSlab>> SLABS_FIREPROOF = new ArrayList<>();
            public static final List<RegistryObject<BlockArbSlab>> SLABS_DOUBLE_FIREPROOF = new ArrayList<>();
            public static final List<RegistryObject<BlockFireproofVanillaSlab>> SLABS_VANILLA_FIREPROOF = new ArrayList<>();
            public static final List<RegistryObject<BlockFireproofVanillaSlab>> SLABS_VANILLA_DOUBLE_FIREPROOF = new ArrayList<>();

            static {
            
            	    registerIndividualSlabPairs(
            	            () -> BlockArbSlab.createIndividual(
            	                    false, false, EnumForestryWoodType.PRODUCT_VALUES),
            	            () -> BlockArbSlab.createIndividual(
            	                    false, true, EnumForestryWoodType.PRODUCT_VALUES),
            	            EnumForestryWoodType.PRODUCT_VALUES,
            	            wood -> wood + "_slab",
            	            wood -> wood + "_double_slab",
            	            SLABS,
            	            SLABS_DOUBLE
            	    );

            	    registerIndividualSlabPairs(
            	            () -> BlockArbSlab.createIndividual(
            	                    true, false, EnumForestryWoodType.PRODUCT_VALUES),
            	            () -> BlockArbSlab.createIndividual(
            	                    true, true, EnumForestryWoodType.PRODUCT_VALUES),
            	            EnumForestryWoodType.PRODUCT_VALUES,
            	            wood -> wood + "_fireproof_slab",
            	            wood -> wood + "_fireproof_double_slab",
            	            SLABS_FIREPROOF,
            	            SLABS_DOUBLE_FIREPROOF
            	    );

            	    registerIndividualSlabPairs(
            	            () -> BlockFireproofVanillaSlab.createIndividual(false),
            	            () -> BlockFireproofVanillaSlab.createIndividual(true),
            	            EnumVanillaWoodType.VALUES,
            	            wood -> wood + "_vanilla_fireproof_slab",
            	            wood -> wood + "_vanilla_fireproof_double_slab",
            	            SLABS_VANILLA_FIREPROOF,
            	            SLABS_VANILLA_DOUBLE_FIREPROOF
            	    );
            	
            }



			/* =========================================================
			 * Arboriculture: Fences
			 * ========================================================= */

            public static final List<RegistryObject<BlockArbFence>> FENCES =
                    registerIndividualWoodBlocks(
                            () -> BlockArbFence.createIndividual(
                                    false, EnumForestryWoodType.PRODUCT_VALUES),
                            EnumForestryWoodType.PRODUCT_VALUES,
                            wood -> wood + "_fence",
                            ItemBlockWood::new
                    );

            public static final List<RegistryObject<BlockArbFence>> FENCES_FIREPROOF =
                    registerIndividualWoodBlocks(
                            () -> BlockArbFence.createIndividual(
                                    true, EnumForestryWoodType.PRODUCT_VALUES),
                            EnumForestryWoodType.PRODUCT_VALUES,
                            wood -> wood + "_fireproof_fence",
                            ItemBlockWood::new
                    );

            public static final List<RegistryObject<BlockFireproofVanillaFence>> FENCES_VANILLA_FIREPROOF =
                    registerIndividualWoodBlocks(BlockFireproofVanillaFence::createIndividual,
                            EnumVanillaWoodType.VALUES, wood -> wood + "_vanilla_fireproof_fence",
                            ItemBlockWood::new);
            
            public static final RegistryObject<BlockMultiFence> MULTIFENCE =
                    registerArboricultureBlock(
                            "multifence",
                            BlockMultiFence::new,
                            ItemMetadata::new
                    );

			/* =========================================================
			 * Arboriculture: Fence gates
			 * ========================================================= */

			public static final List<RegistryObject<BlockForestryFenceGate<EnumForestryWoodType>>> FENCE_GATES =
					registerFenceGates(false);

			public static final List<RegistryObject<BlockForestryFenceGate<EnumForestryWoodType>>> FENCE_GATES_FIREPROOF =
					registerFenceGates(true);

			public static final List<RegistryObject<BlockForestryFenceGate<EnumVanillaWoodType>>> FENCE_GATES_VANILLA_FIREPROOF =
					registerVanillaFenceGates();

			/* =========================================================
			 * Arboriculture: Stairs
			 * ========================================================= */

			public static final List<RegistryObject<BlockForestryStairs<EnumForestryWoodType>>> STAIRS =
					registerStairs(false);

			public static final List<RegistryObject<BlockForestryStairs<EnumForestryWoodType>>> STAIRS_FIREPROOF =
					registerStairs(true);

			public static final List<RegistryObject<BlockForestryStairs<EnumVanillaWoodType>>> STAIRS_VANILLA_FIREPROOF =
					registerVanillaStairs();

			/* =========================================================
			 * Arboriculture: Doors
			 * ========================================================= */

			public static final List<RegistryObject<BlockArbDoor>> DOORS =
					registerDoors();

			/* =========================================================
			 * Arboriculture: Saplings and leaves
			 * ========================================================= */

			public static final RegistryObject<BlockSapling> SAPLING_GE =
					registerArboricultureBlock(
							"sapling_ge",
							BlockRegistration::createSapling,
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockForestryLeaves> LEAVES =
					registerArboricultureBlock(
							"leaves",
							() -> new BlockForestryLeaves(
									BlockEntityRegistration.LEAVES::get
									),
							ItemBlockLeaves::new
							);

			public static final Map<String, BlockState> SPECIES_TO_LEAVES_DEFAULT =
					new HashMap<>();

			public static final Map<String, BlockState> SPECIES_TO_LEAVES_DEFAULT_FRUIT =
					new HashMap<>();

			private static final Map<String, BlockState> SPECIES_TO_LEAVES_DECORATIVE =
					new HashMap<>();

			public static final List<RegistryObject<BlockDefaultLeaves>> LEAVES_DEFAULT =
					registerDefaultLeaves();

			public static final List<RegistryObject<BlockDefaultLeavesFruit>> LEAVES_DEFAULT_FRUIT =
					registerDefaultFruitLeaves();

			public static final List<RegistryObject<BlockDecorativeLeaves>> LEAVES_DECORATIVE =
					registerDecorativeLeaves();

			/* =========================================================
			 * Arboriculture: Fruit pods
			 * ========================================================= */

			public static final Map<String, BlockFruitPod> PODS_MAP =
					new HashMap<>();

			public static final List<RegistryObject<BlockFruitPod>> PODS =
					registerFruitPods();

			/* =========================================================
			 * Arboriculture: Machines
			 * ========================================================= */

			public static final RegistryObject<BlockArboriculture> TREE_CHEST =
					registerArboricultureBlock(
							"tree_chest",
							() -> new BlockArboriculture(BlockTypeArboricultureTesr.ARB_CHEST),
							ItemBlockForestry::new
							);



			/* =========================================================
			 * Arboriculture: Charcoal
			 * ========================================================= */

			public static final RegistryObject<BlockCharcoal> CHARCOAL =
					registerArboricultureBlock(
							"charcoal",
							BlockCharcoal::new,
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockWoodPile> WOOD_PILE =
					registerArboricultureBlock(
							"wood_pile",
							BlockWoodPile::new,
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockDecorativeWoodPile> WOOD_PILE_DECORATIVE =
					registerArboricultureBlock(
							"wood_pile_decorative",
							BlockDecorativeWoodPile::new,
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockLoam> LOAM =
					registerArboricultureBlock(
							"loam",
							BlockLoam::new,
							ItemBlockForestry::new
							);

			public static final List<RegistryObject<BlockAsh>> ASH =
					registerAshBlocks();



			public static final RegistryObject<BlockHabitatFormer> HABITAT_FORMER =
					registerArboricultureBlock(
							"habitat_former",
							BlockHabitatFormer::new,
							ItemBlockForestry::new
							);

			/* =========================================================
			 * Core
			 * ========================================================= */

			public static final RegistryObject<BlockCore> ANALYZER =
					registerArboricultureBlock(
							"analyzer",
							() -> new BlockCore(BlockTypeCoreTesr.ANALYZER),
							ItemBlockTesr::new
							);

			public static final RegistryObject<BlockBogEarth> BOG_EARTH =
					registerArboricultureBlock(
							"bog_earth",
							BlockBogEarth::new,
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockHumus> HUMUS =
					registerArboricultureBlock(
							"humus",
							BlockHumus::new,
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockResourceOre> RESOURCES_APATITE =
					registerArboricultureBlock(
							"resources_apatite",
							() -> new BlockResourceOre(EnumResourceType.APATITE),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockResourceOre> RESOURCES_COPPER =
					registerArboricultureBlock(
							"resources_copper",
							() -> new BlockResourceOre(EnumResourceType.COPPER),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockResourceOre> RESOURCES_TIN =
					registerArboricultureBlock(
							"resources_tin",
							() -> new BlockResourceOre(EnumResourceType.TIN),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockResourceStorage> RESOURCE_STORAGE_APATITE =
					registerArboricultureBlock(
							"resource_storage_apatite",
							() -> new BlockResourceStorage(EnumResourceType.APATITE),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockResourceStorage> RESOURCE_STORAGE_COPPER =
					registerArboricultureBlock(
							"resource_storage_copper",
							() -> new BlockResourceStorage(EnumResourceType.COPPER),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockResourceStorage> RESOURCE_STORAGE_TIN =
					registerArboricultureBlock(
							"resource_storage_tin",
							() -> new BlockResourceStorage(EnumResourceType.TIN),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockResourceStorage> RESOURCE_STORAGE_BRONZE =
					registerArboricultureBlock(
							"resource_storage_bronze",
							() -> new BlockResourceStorage(EnumResourceType.BRONZE),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockAshBrick> ASH_BRICK =
					registerArboricultureBlock(
							"ash_brick",
							BlockAshBrick::new,
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockAshStairs> ASH_STAIRS =
					registerArboricultureBlock(
							"ash_stairs",
							() -> new BlockAshStairs(ASH_BRICK.get().defaultBlockState()),
							ItemBlockForestry::new
							);
			/* ========================================================
			 * Database Registration
			 * ======================================================== */

			public static final RegistryObject<BlockDatabase> DATABASE =
					registerArboricultureBlock(
							"database",
							() -> new BlockDatabase(BlockTypeDatabase.DATABASE),
							ItemBlockForestry::new
							);
			/* =========================================================
			 * Energy Registration
			 * ========================================================= */

			public static final RegistryObject<BlockEngine> PEAT_ENGINE =
					registerArboricultureBlock(
							"engine_peat",
							() -> new BlockEngine(BlockTypeEngine.PEAT),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockEngine> BIOGAS_ENGINE =
					registerArboricultureBlock(
							"engine_biogas",
							() -> new BlockEngine(BlockTypeEngine.BIOGAS),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockEngine> CLOCKWORK_ENGINE =
					registerArboricultureBlock(
							"engine_clockwork",
							() -> new BlockEngine(BlockTypeEngine.CLOCKWORK),
							ItemBlockForestry::new
							);

			/* =========================================================
			 * Factory
			 * ========================================================= */

			public static final RegistryObject<BlockFactoryTESR> BOTTLER =
					registerArboricultureBlock(
							"bottler",
							() -> new BlockFactoryTESR(BlockTypeFactoryTesr.BOTTLER),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockFactoryTESR> CARPENTER =
					registerArboricultureBlock(
							"carpenter",
							() -> new BlockFactoryTESR(BlockTypeFactoryTesr.CARPENTER),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockFactoryTESR> CENTRIFUGE =
					registerArboricultureBlock(
							"centrifuge",
							() -> new BlockFactoryTESR(BlockTypeFactoryTesr.CENTRIFUGE),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockFactoryTESR> FERMENTER =
					registerArboricultureBlock(
							"fermenter",
							() -> new BlockFactoryTESR(BlockTypeFactoryTesr.FERMENTER),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockFactoryTESR> MOISTENER =
					registerArboricultureBlock(
							"moistener",
							() -> new BlockFactoryTESR(BlockTypeFactoryTesr.MOISTENER),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockFactoryTESR> SQUEEZER =
					registerArboricultureBlock(
							"squeezer",
							() -> new BlockFactoryTESR(BlockTypeFactoryTesr.SQUEEZER),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockFactoryTESR> STILL =
					registerArboricultureBlock(
							"still",
							() -> new BlockFactoryTESR(BlockTypeFactoryTesr.STILL),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockFactoryTESR> RAINMAKER =
					registerArboricultureBlock(
							"rainmaker",
							() -> new BlockFactoryTESR(BlockTypeFactoryTesr.RAINMAKER),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockFactoryPlain> FABRICATOR =
					registerArboricultureBlock(
							"fabricator",
							() -> new BlockFactoryPlain(BlockTypeFactoryPlain.FABRICATOR),
							ItemBlockNBT::new
							);

			public static final RegistryObject<BlockFactoryPlain> RAINTANK =
					registerArboricultureBlock(
							"raintank",
							() -> new BlockFactoryPlain(BlockTypeFactoryPlain.RAINTANK),
							ItemBlockNBT::new
							);

			/* =========================================================
			 * Farming
			 * ========================================================= */

			public static final RegistryObject<BlockMushroom> MUSHROOM =
					registerArboricultureBlock(
							"mushroom",
							BlockMushroom::new,
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockFarm> FARM =
					registerArboricultureBlock(
							"ffarm",
							() -> new BlockFarm(
									net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
									),
							ItemBlockFarm::new
							);

			/* =========================================================
			 * Butterflies registration
			 * ========================================================= */

			public static final RegistryObject<BlockLepidopterology> BUTTERFLY_CHEST =
					registerArboricultureBlock(
							"butterfly_chest",
							() -> new BlockLepidopterology(
									BlockTypeLepidopterologyTesr.LEPICHEST
									),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockCocoon> COCOON =
					registerArboricultureBlock(
							"cocoon",
							() -> new BlockCocoon(BlockEntityRegistration.COCOON::get),
							ItemBlockForestry::new
							);

			public static final RegistryObject<BlockSolidCocoon> SOLID_COCOON =
					registerArboricultureBlock(
							"cocoon_solid",
							() -> new BlockSolidCocoon(BlockEntityRegistration.SOLID_COCOON::get),
							ItemBlockForestry::new
							);

			/* =========================================================
			 * Sorting
			 * ========================================================= */

			public static final RegistryObject<BlockGeneticFilter> GENETIC_FILTER =
					registerArboricultureBlock(
							"genetic_filter",
							() -> new BlockGeneticFilter(
									BlockEntityRegistration.GENETIC_FILTER::get
									),
							ItemBlockForestry::new
							);

			/* =========================================================
			 * Cultivation
			 * ========================================================= */

			

			/* =========================================================
			 * Worktable
			 * ========================================================= */

			public static final RegistryObject<BlockWorktable> WORKTABLE =
					registerArboricultureBlock(
							"worktable",
							() -> new BlockWorktable(
									dragonshoard.arboretum.worktable.blocks.BlockTypeWorktable.WORKTABLE
									),
							ItemBlockNBT::new
							);
			
			/* =========================================================
			 * Botany
			 * ========================================================= */

			public static final RegistryObject<BlockCeramic> BOTANY_CERAMIC =
			        BLOCKS.register("ceramic", BlockCeramic::new);

			public static final RegistryObject<BlockCeramicPatterned> BOTANY_CERAMIC_PATTERN =
			        BLOCKS.register("ceramic_pattern", BlockCeramicPatterned::new);

			public static final RegistryObject<BlockStainedGlass> BOTANY_STAINED_GLASS =
			        BLOCKS.register("stained", BlockStainedGlass::new);

			public static final RegistryObject<BlockCeramicBrick> BOTANY_CERAMIC_BRICK =
			        BLOCKS.register("ceramic_brick", BlockCeramicBrick::new);

			public static final RegistryObject<BlockFlower> BOTANY_FLOWER =
			        BLOCKS.register("flower", BlockFlower::new);
			
			public static final RegistryObject<BlockPlant> BOTANY_PLANT =
			        registerArboricultureBlock(
			                "plant",
			                BlockPlant::new,
			                ItemWeed::new);

			public static final RegistryObject<BlockSoil> BOTANY_SOIL =
			        registerArboricultureBlock(
			                "soil",
			                () -> new BlockSoil(EnumSoilType.SOIL, "soil", false),
			                ItemSoil::new);

			public static final RegistryObject<BlockSoil> BOTANY_LOAM =
			        registerArboricultureBlock(
			        		"botany_loam",
			                () -> new BlockSoil(EnumSoilType.LOAM, "loam", false),
			                ItemSoil::new);

			public static final RegistryObject<BlockSoil> BOTANY_FLOWERBED =
			        registerArboricultureBlock(
			                "flowerbed",
			                () -> new BlockSoil(EnumSoilType.FLOWERBED, "flowerbed", false),
			                ItemSoil::new);

			public static final RegistryObject<BlockSoil> BOTANY_SOIL_NO_WEED =
			        registerArboricultureBlock(
			                "soil_no_weed",
			                () -> new BlockSoil(EnumSoilType.SOIL, "soil_no_weed", true),
			                ItemSoil::new);

			public static final RegistryObject<BlockSoil> BOTANY_LOAM_NO_WEED =
			        registerArboricultureBlock(
			                "loam_no_weed",
			                () -> new BlockSoil(EnumSoilType.LOAM, "loam_no_weed", true),
			                ItemSoil::new);

			public static final RegistryObject<BlockSoil> BOTANY_FLOWERBED_NO_WEED =
			        registerArboricultureBlock(
			                "flowerbed_no_weed",
			                () -> new BlockSoil(
			                        EnumSoilType.FLOWERBED,
			                        "flowerbed_no_weed",
			                        true),
			                ItemSoil::new);
			
			/* =========================================================
			 * Carpentry
			 * ========================================================= */

			public static final RegistryObject<BlockCarpentry> CARPENTRY =
			        BLOCKS.register("carpentry", () -> new BlockCarpentry("carpentry"));

			public static final RegistryObject<BlockCarpentryPanel> CARPENTRY_PANEL =
			        BLOCKS.register("carpentry_panel", BlockCarpentryPanel::new);

			public static final RegistryObject<BlockStainedDesign> STAINED_GLASS =
			        BLOCKS.register("stained_glass", BlockStainedDesign::new);
			
			public static final RegistryObject<BlockHops> HOPS =
			        BLOCKS.register("hops", BlockHops::new);
		
			

			/* =========================================================
			 * Shared registration helpers
			 * ========================================================= */

			private static RegistryObject<BlockAlveary> registerAlveary(
					BlockAlvearyType type) {

				return registerApicultureBlock(
						"alveary_" + type,
						() -> ALVEARY_BLOCKS.get(type).get(),
						block -> new ItemBlockForestry<>(block)
						);
			}

			private static <B extends Block> RegistryObject<B> registerApicultureBlock(
					String name,
					Supplier<? extends B> factory,
					Function<B, ? extends Item> itemFactory) {

				RegistryObject<B> block = BLOCKS.register(name, factory);
				ItemRegistration.register(name, () -> itemFactory.apply(block.get()));
				return block;
			}

			private static <B extends Block> RegistryObject<B> registerArboricultureBlock(
					String name,
					Supplier<? extends B> factory,
					Function<B, ? extends Item> itemFactory) {

				RegistryObject<B> block = BLOCKS.register(name, factory);

				ItemRegistration.register(
						name,
						() -> itemFactory.apply(block.get())
						);

				return block;
			}

			private static <B extends Block & IWoodTyped, W extends Enum<W>>
			List<RegistryObject<B>> registerIndividualWoodBlocks(
					Supplier<List<B>> blockFactory,
					W[] woodTypes,
					Function<W, String> nameFactory,
					Function<B, ? extends Item> itemFactory) {

				List<RegistryObject<B>> registered = new ArrayList<>();
				Supplier<List<B>> blocks = memoize(blockFactory);

				for (int i = 0; i < woodTypes.length; i++) {
					final int index = i;
					String name = nameFactory.apply(woodTypes[i]);

					registered.add(registerArboricultureBlock(
							name,
							() -> blocks.get().get(index),
							itemFactory
							));
				}

				return registered;
			}

			private static <B extends Block & IWoodTyped>
			List<RegistryObject<B>> registerWoodBlocks(
					Supplier<List<B>> blockFactory,
					int blockCount,
					IntFunction<String> nameFactory,
					Function<B, ? extends Item> itemFactory) {

				List<RegistryObject<B>> registered = new ArrayList<>();

				Supplier<List<B>> lazyBlocks = new Supplier<>() {
					private List<B> blocks;

					@Override
					public synchronized List<B> get() {
						if (blocks == null) {
							blocks = blockFactory.get();
						}
						return blocks;
					}
				};

				for (int i = 0; i < blockCount; i++) {
					final int blockNumber = i;

					registered.add(registerArboricultureBlock(
							nameFactory.apply(blockNumber),
							() -> lazyBlocks.get().get(blockNumber),
							itemFactory
							));
				}

				return registered;
			}


			            private static <B extends BlockForestrySlab<?>, W>
            void registerIndividualSlabPairs(
                    Supplier<List<B>> singleFactory, Supplier<List<B>> doubleFactory,
                    W[] woodTypes, Function<W, String> singleNameFactory,
                    Function<W, String> doubleNameFactory,
                    List<RegistryObject<B>> singleRegistered,
                    List<RegistryObject<B>> doubleRegistered) {
                Supplier<List<B>> singleSlabs = memoize(singleFactory);
                Supplier<List<B>> doubleSlabs = memoize(doubleFactory);
                for (int i = 0; i < woodTypes.length; i++) {
                    final int index = i;
                    W woodType = woodTypes[i];
                    String singleName = singleNameFactory.apply(woodType);
                    String doubleName = doubleNameFactory.apply(woodType);
                    RegistryObject<B> singleObject = BLOCKS.register(singleName,
                            () -> singleSlabs.get().get(index));
                    RegistryObject<B> doubleObject = BLOCKS.register(doubleName,
                            () -> doubleSlabs.get().get(index));
                    ItemRegistration.register(singleName,
                            () -> new ItemBlockWoodSlab(singleObject.get(),
                                    singleObject.get(), doubleObject.get()));
                    singleRegistered.add(singleObject);
                    doubleRegistered.add(doubleObject);
                }
            }

			private static <T> Supplier<T> memoize(Supplier<T> factory) {
			    return new Supplier<>() {
			        private T value;
			        private boolean initialized;

			        @Override
			        public synchronized T get() {
			            if (!initialized) {
			                value = factory.get();
			                initialized = true;
			            }

			            return value;
			        }
			    };
			}



			private static List<RegistryObject<BlockForestryFenceGate<EnumForestryWoodType>>>
			registerFenceGates(boolean fireproof) {

				List<RegistryObject<BlockForestryFenceGate<EnumForestryWoodType>>> registered =
						new ArrayList<>();

				for (EnumForestryWoodType woodType : EnumForestryWoodType.PRODUCT_VALUES) {
					String name = fireproof
							? "fence_gates_fireproof_" + woodType
									: "fence_gates_" + woodType;

					registered.add(registerArboricultureBlock(
							name,
							() -> new BlockForestryFenceGate<>(fireproof, woodType),
							ItemBlockWood::new
							));
				}

				return registered;
			}

			private static List<RegistryObject<BlockForestryFenceGate<EnumVanillaWoodType>>>
			registerVanillaFenceGates() {

				List<RegistryObject<BlockForestryFenceGate<EnumVanillaWoodType>>> registered =
						new ArrayList<>();

				for (EnumVanillaWoodType woodType : EnumVanillaWoodType.VALUES) {
					registered.add(registerArboricultureBlock(
							"fence_gates_vanilla_fireproof_" + woodType,
							() -> new BlockForestryFenceGate<>(true, woodType),
							ItemBlockWood::new
							));
				}

				return registered;
			}

			private static List<RegistryObject<BlockForestryStairs<EnumForestryWoodType>>>
			registerStairs(boolean fireproof) {

				List<RegistryObject<BlockForestryStairs<EnumForestryWoodType>>> registered =
						new ArrayList<>();

				for (EnumForestryWoodType woodType : EnumForestryWoodType.PRODUCT_VALUES) {
					String name = fireproof
							? "stairs_fireproof_" + woodType
									: "stairs_" + woodType;

					registered.add(registerArboricultureBlock(
							name,
							() -> new BlockForestryStairs<>(
									fireproof,
									Blocks.OAK_PLANKS.defaultBlockState(),
									woodType
									),
							ItemBlockWood::new
							));
				}

				return registered;
			}

			private static List<RegistryObject<BlockForestryStairs<EnumVanillaWoodType>>>
			registerVanillaStairs() {

				List<RegistryObject<BlockForestryStairs<EnumVanillaWoodType>>> registered =
						new ArrayList<>();

				for (EnumVanillaWoodType woodType : EnumVanillaWoodType.VALUES) {
					registered.add(registerArboricultureBlock(
							"stairs_vanilla_fireproof_" + woodType,
							() -> new BlockForestryStairs<>(
									true,
									Blocks.OAK_PLANKS.defaultBlockState(),
									woodType
									),
							ItemBlockWood::new
							));
				}

				return registered;
			}

			private static List<RegistryObject<BlockArbDoor>> registerDoors() {
				List<RegistryObject<BlockArbDoor>> registered = new ArrayList<>();

				for (EnumForestryWoodType woodType : EnumForestryWoodType.PRODUCT_VALUES) {
					registered.add(registerArboricultureBlock(
							"doors_" + woodType,
							() -> new BlockArbDoor(woodType),
							ItemBlockWoodDoor::new
							));
				}

				return registered;
			}


			private static BlockSapling createSapling() {
				TreeDefinition.preInit();
				return new BlockSapling(BlockEntityRegistration.SAPLING::get);
			}

			private static List<RegistryObject<BlockDefaultLeaves>> registerDefaultLeaves() {
				List<RegistryObject<BlockDefaultLeaves>> registered = new ArrayList<>();

				int blockCount = PropertyTreeType.getBlockCount(4);

				Supplier<List<BlockDefaultLeaves>> blocks = memoize(() -> {
					List<BlockDefaultLeaves> created = BlockDefaultLeaves.create();

					for (BlockDefaultLeaves block : created) {
						PropertyTreeType property = block.getVariant();

						for (TreeDefinition tree : property.getAllowedValues()) {
							BlockState state = block.defaultBlockState()
									.setValue(property, tree);

							SPECIES_TO_LEAVES_DEFAULT.put(tree.getUID(), state);
						}
					}

					return created;
				});

				for (int i = 0; i < blockCount; i++) {
					final int blockNumber = i;

					registered.add(registerArboricultureBlock(
							"leaves_default_" + blockNumber,
							() -> blocks.get().get(blockNumber),
							ItemBlockLeaves::new
							));
				}

				return registered;
			}

			private static List<RegistryObject<BlockDefaultLeavesFruit>> registerDefaultFruitLeaves() {
				List<RegistryObject<BlockDefaultLeavesFruit>> registered = new ArrayList<>();

				int blockCount = PropertyTreeTypeFruit.getBlockCount(4);

				Supplier<List<BlockDefaultLeavesFruit>> blocks = memoize(() -> {
					List<BlockDefaultLeavesFruit> created =
							BlockDefaultLeavesFruit.create();

					for (BlockDefaultLeavesFruit block : created) {
						PropertyTreeTypeFruit property = block.getVariant();

						for (PropertyTreeTypeFruit.LeafVariant variant :
							property.getAllowedValues()) {

							BlockState state = block.defaultBlockState()
									.setValue(property, variant);

							SPECIES_TO_LEAVES_DEFAULT_FRUIT.put(
									variant.definition.getUID(),
									state
									);
						}
					}

					return created;
				});

				for (int i = 0; i < blockCount; i++) {
					final int blockNumber = i;

					registered.add(registerArboricultureBlock(
							"leaves_default_fruit_" + blockNumber,
							() -> blocks.get().get(blockNumber),
							ItemBlockLeaves::new
							));
				}

				return registered;
			}

			private static List<RegistryObject<BlockDecorativeLeaves>> registerDecorativeLeaves() {
				List<RegistryObject<BlockDecorativeLeaves>> registered = new ArrayList<>();

				int blockCount = PropertyTreeType.getBlockCount(16);

				Supplier<List<BlockDecorativeLeaves>> blocks = memoize(() -> {
					List<BlockDecorativeLeaves> created =
							BlockDecorativeLeaves.create();

					for (BlockDecorativeLeaves block : created) {
						PropertyTreeType property = block.getVariant();

						for (TreeDefinition tree : property.getAllowedValues()) {
							BlockState state = block.defaultBlockState()
									.setValue(property, tree);

							SPECIES_TO_LEAVES_DECORATIVE.put(tree.getUID(), state);
						}
					}

					return created;
				});

				for (int i = 0; i < blockCount; i++) {
					final int blockNumber = i;

					registered.add(registerArboricultureBlock(
							"leaves_decorative_" + blockNumber,
							() -> blocks.get().get(blockNumber),
							ItemBlockDecorativeLeaves::new
							));
				}

				return registered;
			}

			private static List<RegistryObject<BlockFruitPod>> registerFruitPods() {
				AlleleFruits.registerAlleles();

				MinecraftForge.EVENT_BUS.post(
						new AlleleRegisterEvent<>(IAlleleFruit.class)
						);

				List<RegistryObject<BlockFruitPod>> registered = new ArrayList<>();

				for (IAlleleFruit fruit : AlleleFruits.getFruitAllelesWithModels()) {
					RegistryObject<BlockFruitPod> object = BLOCKS.register(
							"pods_" + fruit.getModelName(),
							() -> {
								BlockFruitPod block = BlockFruitPod.create(fruit);
								PODS_MAP.put(fruit.getUID(), block);
								return block;
							}
							);

					registered.add(object);
				}

				return registered;
			}

			/* =========================================================
			 * Registry lookups
			 * ========================================================= */

			public static BlockState getDefaultLeaves(String speciesUid) {
				return SPECIES_TO_LEAVES_DEFAULT.get(speciesUid);
			}

			public static BlockState getDefaultLeavesFruit(String speciesUid) {
				return SPECIES_TO_LEAVES_DEFAULT_FRUIT.get(speciesUid);
			}

			public static ItemStack getDecorativeLeaves(String speciesUid) {
				BlockState state = SPECIES_TO_LEAVES_DECORATIVE.get(speciesUid);

				if (state == null) {
					return ItemStack.EMPTY;
				}

				ItemStack stack = new ItemStack(state.getBlock());

				CompoundTag blockStateTag = new CompoundTag();

				state.getProperties().forEach(property ->
				blockStateTag.putString(
						property.getName(),
						getPropertyValueName(state, property)
						)
						);

				stack.getOrCreateTag().put("BlockStateTag", blockStateTag);

				return stack;
			}

			@SuppressWarnings({"rawtypes", "unchecked"})
			private static String getPropertyValueName(
					BlockState state,
					net.minecraft.world.level.block.state.properties.Property property) {

				Comparable value = state.getValue(property);
				return property.getName(value);
			}

			public static BlockFruitPod getFruitPod(IAlleleFruit fruit) {
				return PODS_MAP.get(fruit.getUID());
			}

			/* =========================================================
			 * Event registration
			 * ========================================================= */

			public static void register(IEventBus modEventBus) {
				BLOCKS.register(modEventBus);
			}


			private BlockRegistration() {
			}
			private static List<RegistryObject<BlockAsh>> registerAshBlocks() {
				List<RegistryObject<BlockAsh>> registered = new ArrayList<>();

				for (int i = 0; i < 4; i++) {
					final int amount = i * 16;

					registered.add(registerArboricultureBlock(
							"ash_block_" + i,
							() -> new BlockAsh(amount),
							ItemBlockForestry::new
							));
				}

				return registered;
			}
			
			public static <B extends Block> B registerBotanyBlock(
			        String name,
			        B block,
			        Function<B, ? extends Item> itemFactory) {

			    BLOCKS.register(name, () -> block);

			    ItemRegistration.register(
			            name,
			            () -> itemFactory.apply(block)
			            );

			    return block;
			}
}
