package dragonshoard.arboretum.registration;

import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyFan;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyFrame;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyHatchery;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyHeater;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyHygroregulator;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyLighting;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyMutator;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyPlain;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyRainShield;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearySieve;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyStabiliser;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyStimulator;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearySwarmer;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyTransmission;
import dragonshoard.arboretum.apiculture.tiles.TileApiaristChest;
import dragonshoard.arboretum.apiculture.tiles.TileApiary;
import dragonshoard.arboretum.apiculture.tiles.TileBeeHouse;
import dragonshoard.arboretum.apiculture.tiles.TileCandle;
import dragonshoard.arboretum.arboriculture.tiles.TileArboristChest;
import dragonshoard.arboretum.arboriculture.tiles.TileFruitPod;
import dragonshoard.arboretum.arboriculture.tiles.TileLeaves;
import dragonshoard.arboretum.arboriculture.tiles.TileSapling;
import dragonshoard.arboretum.botany.tile.TileCeramic;
import dragonshoard.arboretum.botany.tile.TileCeramicBrick;
import dragonshoard.arboretum.botany.tile.TileEntityFlower;
import dragonshoard.arboretum.climatology.tiles.TileHabitatFormer;
import dragonshoard.arboretum.core.blocks.TileEntityMetadata;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.tiles.TileAnalyzer;
import dragonshoard.arboretum.database.tiles.TileDatabase;
import dragonshoard.arboretum.energy.tiles.TileEngineBiogas;
import dragonshoard.arboretum.energy.tiles.TileEngineClockwork;
import dragonshoard.arboretum.energy.tiles.TileEnginePeat;
import dragonshoard.arboretum.factory.tiles.TileBottler;
import dragonshoard.arboretum.factory.tiles.TileCarpenter;
import dragonshoard.arboretum.factory.tiles.TileCentrifuge;
import dragonshoard.arboretum.factory.tiles.TileFabricator;
import dragonshoard.arboretum.factory.tiles.TileFermenter;
import dragonshoard.arboretum.factory.tiles.TileMillRainmaker;
import dragonshoard.arboretum.factory.tiles.TileMoistener;
import dragonshoard.arboretum.factory.tiles.TileRaintank;
import dragonshoard.arboretum.factory.tiles.TileSqueezer;
import dragonshoard.arboretum.factory.tiles.TileStill;
import dragonshoard.arboretum.farming.tiles.TileFarmControl;
import dragonshoard.arboretum.farming.tiles.TileFarmGearbox;
import dragonshoard.arboretum.farming.tiles.TileFarmHatch;
import dragonshoard.arboretum.farming.tiles.TileFarmPlain;
import dragonshoard.arboretum.farming.tiles.TileFarmValve;
import dragonshoard.arboretum.lepidopterology.tiles.TileCocoon;
import dragonshoard.arboretum.lepidopterology.tiles.TileLepidopteristChest;
import dragonshoard.arboretum.sorting.tiles.TileGeneticFilter;
import dragonshoard.arboretum.worktable.tiles.TileWorktable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class BlockEntityRegistration {

	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
	        DeferredRegister.create(
	                ForgeRegistries.BLOCK_ENTITY_TYPES,
	                Constants.ASSETS
	        );

    public static final RegistryObject<BlockEntityType<TileSapling>> SAPLING =
            BLOCK_ENTITIES.register(
                    "sapling",
                    BlockEntityRegistration::createSaplingType
            );

    public static final RegistryObject<BlockEntityType<TileLeaves>> LEAVES =
            BLOCK_ENTITIES.register(
                    "leaves",
                    BlockEntityRegistration::createLeavesType
            );

    public static final RegistryObject<BlockEntityType<TileFruitPod>> FRUIT_POD =
            BLOCK_ENTITIES.register(
                    "fruit_pod",
                    BlockEntityRegistration::createFruitPodType
            );

    public static final RegistryObject<BlockEntityType<TileCandle>> CANDLE =
            BLOCK_ENTITIES.register(
                    "candle",
                    BlockEntityRegistration::createCandleType
            );

    public static final RegistryObject<BlockEntityType<TileAlvearyPlain>> ALVEARY_PLAIN =
            BLOCK_ENTITIES.register(
                    "alveary_plain",
                    () -> BlockEntityType.Builder.of(
                            BlockEntityRegistration::createAlvearyPlain,
                            BlockRegistration.ALVEARY_PLAIN.get()
                    ).build(null)
            );
    public static final RegistryObject<BlockEntityType<TileEntityMetadata>> METADATA =
            BLOCK_ENTITIES.register(
                    "metadata",
                    () -> BlockEntityType.Builder.of(
                            TileEntityMetadata::new,
                            BlockRegistration.BOTANY_STAINED_GLASS.get(),
                            BlockRegistration.MULTIFENCE.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<TileAlvearyFan>> ALVEARY_FAN =
            BLOCK_ENTITIES.register(
                    "alveary_fan",
                    () -> BlockEntityType.Builder.of(
                            BlockEntityRegistration::createAlvearyFan,
                            BlockRegistration.ALVEARY_FAN.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<TileAlvearyHeater>> ALVEARY_HEATER =
            BLOCK_ENTITIES.register(
                    "alveary_heater",
                    () -> BlockEntityType.Builder.of(
                            BlockEntityRegistration::createAlvearyHeater,
                            BlockRegistration.ALVEARY_HEATER.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<TileAlvearyHygroregulator>> ALVEARY_HYGRO =
            BLOCK_ENTITIES.register(
                    "alveary_hygro",
                    () -> BlockEntityType.Builder.of(
                            BlockEntityRegistration::createAlvearyHygroregulator,
                            BlockRegistration.ALVEARY_HYGRO.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<TileAlvearySieve>> ALVEARY_SIEVE =
            BLOCK_ENTITIES.register(
                    "alveary_sieve",
                    () -> BlockEntityType.Builder.of(
                            BlockEntityRegistration::createAlvearySieve,
                            BlockRegistration.ALVEARY_SIEVE.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<TileAlvearyStabiliser>> ALVEARY_STABILISER =
            BLOCK_ENTITIES.register(
                    "alveary_stabiliser",
                    () -> BlockEntityType.Builder.of(
                            BlockEntityRegistration::createAlvearyStabiliser,
                            BlockRegistration.ALVEARY_STABILISER.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<TileAlvearySwarmer>> ALVEARY_SWARMER =
            BLOCK_ENTITIES.register(
                    "alveary_swarmer",
                    () -> BlockEntityType.Builder.of(
                            BlockEntityRegistration::createAlvearySwarmer,
                            BlockRegistration.ALVEARY_SWARMER.get()
                    ).build(null)
            );
    
    public static final RegistryObject<BlockEntityType<TileAlvearyRainShield>> ALVEARY_RAIN_SHIELD =
            BLOCK_ENTITIES.register(
                    "alveary_rain_shield",
                    () -> BlockEntityType.Builder.of(
                            BlockEntityRegistration::createAlvearyRainShield,
                            BlockRegistration.ALVEARY_RAIN_SHIELD.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<TileAlvearyLighting>> ALVEARY_LIGHTING =
            BLOCK_ENTITIES.register(
                    "alveary_lighting",
                    () -> BlockEntityType.Builder.of(
                            BlockEntityRegistration::createAlvearyLighting,
                            BlockRegistration.ALVEARY_LIGHTING.get()
                    ).build(null)
            );
    
    public static final RegistryObject<BlockEntityType<TileAlvearyMutator>> ALVEARY_MUTATOR =
            BLOCK_ENTITIES.register(
                    "alveary_mutator",
                    () -> BlockEntityType.Builder.of(
                            BlockEntityRegistration::createAlvearyMutator,
                            BlockRegistration.ALVEARY_MUTATOR.get()
                    ).build(null)
            );
    
    public static final RegistryObject<BlockEntityType<TileAlvearyFrame>> ALVEARY_FRAME =
            BLOCK_ENTITIES.register(
                    "alveary_frame",
                    () -> BlockEntityType.Builder.of(
                            BlockEntityRegistration::createAlvearyFrame,
                            BlockRegistration.ALVEARY_FRAME.get()
                    ).build(null)
            );
    public static final RegistryObject<BlockEntityType<TileAlvearyHatchery>> ALVEARY_HATCHERY =
            BLOCK_ENTITIES.register(
                    "alveary_hatchery",
                    () -> BlockEntityType.Builder.of(
                            BlockEntityRegistration::createAlvearyHatchery,
                            BlockRegistration.ALVEARY_HATCHERY.get()
                    ).build(null)
            );
    public static final RegistryObject<BlockEntityType<TileAlvearyTransmission>> ALVEARY_TRANSMISSION =
            BLOCK_ENTITIES.register("alveary_transmission",
                    () -> BlockEntityType.Builder.of(
                            BlockEntityRegistration::createAlvearyTransmission,
                            BlockRegistration.ALVEARY_TRANSMISSION.get()
                    ).build(null));
    public static final RegistryObject<BlockEntityType<TileAlvearyStimulator>> ALVEARY_STIMULATOR =
            BLOCK_ENTITIES.register(
                    "alveary_stimulator",
                    () -> BlockEntityType.Builder.of(
                            BlockEntityRegistration::createAlvearyStimulator,
                            BlockRegistration.ALVEARY_STIMULATOR.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<TileHabitatFormer>> HABITAT_FORMER =
            BLOCK_ENTITIES.register(
                    "habitat_former",
                    BlockEntityRegistration::createHabitatFormerType
            );

    public static final RegistryObject<BlockEntityType<TileEngineBiogas>> BIOGAS_ENGINE =
            BLOCK_ENTITIES.register(
                    "engine_biogas",
                    BlockEntityRegistration::createBiogasEngineType
            );

    public static final RegistryObject<BlockEntityType<TileEnginePeat>> PEAT_ENGINE =
            BLOCK_ENTITIES.register(
                    "engine_peat",
                    BlockEntityRegistration::createPeatEngineType
            );

    public static final RegistryObject<BlockEntityType<TileEngineClockwork>> CLOCKWORK_ENGINE =
            BLOCK_ENTITIES.register(
                    "engine_clockwork",
                    BlockEntityRegistration::createClockworkEngineType
            );

    public static final RegistryObject<BlockEntityType<TileCocoon>> COCOON =
            BLOCK_ENTITIES.register(
                    "cocoon",
                    BlockEntityRegistration::createCocoonType
            );

    public static final RegistryObject<BlockEntityType<TileCocoon>> SOLID_COCOON =
            BLOCK_ENTITIES.register(
                    "cocoon_solid",
                    BlockEntityRegistration::createSolidCocoonType
            );

    public static final RegistryObject<BlockEntityType<TileGeneticFilter>> GENETIC_FILTER =
            BLOCK_ENTITIES.register(
                    "genetic_filter",
                    BlockEntityRegistration::createGeneticFilterType
            );

    public static final RegistryObject<BlockEntityType<TileFarmPlain>> FARM_PLAIN =
            BLOCK_ENTITIES.register(
                    "farm_plain",
                    BlockEntityRegistration::createFarmPlainType
            );

    public static final RegistryObject<BlockEntityType<TileFarmGearbox>> FARM_GEARBOX =
            BLOCK_ENTITIES.register(
                    "farm_gearbox",
                    BlockEntityRegistration::createFarmGearboxType
            );

    public static final RegistryObject<BlockEntityType<TileFarmHatch>> FARM_HATCH =
            BLOCK_ENTITIES.register(
                    "farm_hatch",
                    BlockEntityRegistration::createFarmHatchType
            );

    public static final RegistryObject<BlockEntityType<TileFarmValve>> FARM_VALVE =
            BLOCK_ENTITIES.register(
                    "farm_valve",
                    BlockEntityRegistration::createFarmValveType
            );

    public static final RegistryObject<BlockEntityType<TileFarmControl>> FARM_CONTROL =
            BLOCK_ENTITIES.register(
                    "farm_control",
                    BlockEntityRegistration::createFarmControlType
            );

    public static final RegistryObject<BlockEntityType<TileFabricator>> FABRICATOR =
            BLOCK_ENTITIES.register(
                    "fabricator",
                    BlockEntityRegistration::createTileFabricatorType
            );

    public static final RegistryObject<BlockEntityType<TileRaintank>> RAINTANK =
            BLOCK_ENTITIES.register(
                    "raintank",
                    BlockEntityRegistration::createTileRaintankType
            );

    public static final RegistryObject<BlockEntityType<TileBottler>> BOTTLER =
            BLOCK_ENTITIES.register(
                    "bottler",
                    BlockEntityRegistration::createTileBottlerType
            );

    public static final RegistryObject<BlockEntityType<TileCarpenter>> CARPENTER =
            BLOCK_ENTITIES.register(
                    "carpenter",
                    BlockEntityRegistration::createTileCarpenterType
            );

    public static final RegistryObject<BlockEntityType<TileCentrifuge>> CENTRIFUGE =
            BLOCK_ENTITIES.register(
                    "centrifuge",
                    BlockEntityRegistration::createTileCentrifugeType
            );

    public static final RegistryObject<BlockEntityType<TileFermenter>> FERMENTER =
            BLOCK_ENTITIES.register(
                    "fermenter",
                    BlockEntityRegistration::createTileFermenterType
            );

    public static final RegistryObject<BlockEntityType<TileMoistener>> MOISTENER =
            BLOCK_ENTITIES.register(
                    "moistener",
                    BlockEntityRegistration::createTileMoistenerType
            );

    public static final RegistryObject<BlockEntityType<TileSqueezer>> SQUEEZER =
            BLOCK_ENTITIES.register(
                    "squeezer",
                    BlockEntityRegistration::createTileSqueezerType
            );

    public static final RegistryObject<BlockEntityType<TileStill>> STILL =
            BLOCK_ENTITIES.register(
                    "still",
                    BlockEntityRegistration::createTileStillType
            );

    public static final RegistryObject<BlockEntityType<TileMillRainmaker>> RAINMAKER =
            BLOCK_ENTITIES.register(
                    "rainmaker",
                    BlockEntityRegistration::createTileMillRainmakerType
            );

    public static final RegistryObject<BlockEntityType<TileAnalyzer>> ANALYZER =
            BLOCK_ENTITIES.register(
                    "analyzer",
                    BlockEntityRegistration::createTileAnalyzerType
            );

    public static final RegistryObject<BlockEntityType<TileApiary>> APIARY =
            BLOCK_ENTITIES.register(
                    "apiary",
                    BlockEntityRegistration::createTileApiaryType
            );

    public static final RegistryObject<BlockEntityType<TileBeeHouse>> BEE_HOUSE =
            BLOCK_ENTITIES.register(
                    "bee_house",
                    BlockEntityRegistration::createTileBeeHouseType
            );

    public static final RegistryObject<BlockEntityType<TileApiaristChest>> APIARIST_CHEST =
            BLOCK_ENTITIES.register(
                    "apiarist_chest",
                    BlockEntityRegistration::createTileApiaristChestType
            );

    public static final RegistryObject<BlockEntityType<TileArboristChest>> ARBORIST_CHEST =
            BLOCK_ENTITIES.register(
                    "arborist_chest",
                    BlockEntityRegistration::createTileArboristChestType
            );

    public static final RegistryObject<BlockEntityType<TileDatabase>> DATABASE =
            BLOCK_ENTITIES.register(
                    "database",
                    BlockEntityRegistration::createTileDatabaseType
            );

    public static final RegistryObject<BlockEntityType<TileWorktable>> WORKTABLE =
            BLOCK_ENTITIES.register(
                    "worktable",
                    BlockEntityRegistration::createTileWorktableType
            );

    public static final RegistryObject<BlockEntityType<TileLepidopteristChest>> LEPIDOPTERIST_CHEST =
            BLOCK_ENTITIES.register(
                    "lepidopterist_chest",
                    BlockEntityRegistration::createTileLepidopteristChestType
            );
    
    public static final RegistryObject<BlockEntityType<TileCeramic>> TILE_CERAMIC =
            BLOCK_ENTITIES.register(
                    "ceramic",
                    BlockEntityRegistration::createTileCeramicType
            );

    public static final RegistryObject<BlockEntityType<TileCeramicBrick>> TILE_CERAMIC_BRICK =
            BLOCK_ENTITIES.register(
                    "ceramic_brick",
                    BlockEntityRegistration::createTileCeramicBrickType
            );

    public static final RegistryObject<BlockEntityType<TileEntityFlower>> TILE_FLOWER =
            BLOCK_ENTITIES.register(
                    "tile_flower",
                    BlockEntityRegistration::createTileFlowerType
            );

    private BlockEntityRegistration() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }

    private static BlockEntityType<TileSapling> createSaplingType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileSapling(
                        SAPLING.get(),
                        pos,
                        state
                ),
                BlockRegistration.SAPLING_GE.get()
        ).build(null);
    }

    private static BlockEntityType<TileLeaves> createLeavesType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileLeaves(
                        LEAVES.get(),
                        pos,
                        state
                ),
                BlockRegistration.LEAVES.get()
        ).build(null);
    }

    private static BlockEntityType<TileFruitPod> createFruitPodType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileFruitPod(
                        FRUIT_POD.get(),
                        pos,
                        state
                ),
                BlockRegistration.PODS.stream()
                        .map(RegistryObject::get)
                        .toArray(net.minecraft.world.level.block.Block[]::new)
        ).build(null);
    }

    private static BlockEntityType<TileCandle> createCandleType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileCandle(
                        CANDLE.get(),
                        pos,
                        state
                ),
                BlockRegistration.CANDLE.get()
        ).build(null);
    }

    private static BlockEntityType<TileHabitatFormer> createHabitatFormerType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileHabitatFormer(
                        HABITAT_FORMER.get(),
                        pos,
                        state
                ),
                BlockRegistration.HABITAT_FORMER.get()
        ).build(null);
    }


    private static BlockEntityType<TileEngineBiogas> createBiogasEngineType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileEngineBiogas(
                        BIOGAS_ENGINE.get(),
                        pos,
                        state
                ),
                BlockRegistration.BIOGAS_ENGINE.get()
        ).build(null);
    }
    
    private static BlockEntityType<TileEnginePeat> createPeatEngineType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileEnginePeat(
                        PEAT_ENGINE.get(),
                        pos,
                        state
                ),
                BlockRegistration.PEAT_ENGINE.get()
        ).build(null);
    }

    private static BlockEntityType<TileEngineClockwork> createClockworkEngineType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileEngineClockwork(
                        CLOCKWORK_ENGINE.get(),
                        pos,
                        state
                ),
                BlockRegistration.CLOCKWORK_ENGINE.get()
        ).build(null);
    }
    
    private static BlockEntityType<TileCocoon> createCocoonType() {
        return BlockEntityType.Builder.<TileCocoon>of(
                (pos, state) -> new TileCocoon(
                        COCOON.get(),
                        pos,
                        state,
                        false
                ),
                BlockRegistration.COCOON.get()
        ).build(null);
    }

    private static BlockEntityType<TileCocoon> createSolidCocoonType() {
        return BlockEntityType.Builder.<TileCocoon>of(
                (pos, state) -> new TileCocoon(
                        SOLID_COCOON.get(),
                        pos,
                        state,
                        true
                ),
                BlockRegistration.SOLID_COCOON.get()
        ).build(null);
    }
    
    private static BlockEntityType<TileGeneticFilter> createGeneticFilterType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileGeneticFilter(
                        GENETIC_FILTER.get(),
                        pos,
                        state
                ),
                BlockRegistration.GENETIC_FILTER.get()
        ).build(null);
    }


    private static BlockEntityType<TileFarmPlain> createFarmPlainType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileFarmPlain(FARM_PLAIN.get(), pos, state),
                BlockRegistration.FARM.get()
        ).build(null);
    }

    private static BlockEntityType<TileFarmGearbox> createFarmGearboxType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileFarmGearbox(FARM_GEARBOX.get(), pos, state),
                BlockRegistration.FARM.get()
        ).build(null);
    }

    private static BlockEntityType<TileFarmHatch> createFarmHatchType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileFarmHatch(FARM_HATCH.get(), pos, state),
                BlockRegistration.FARM.get()
        ).build(null);
    }

    private static BlockEntityType<TileFarmValve> createFarmValveType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileFarmValve(FARM_VALVE.get(), pos, state),
                BlockRegistration.FARM.get()
        ).build(null);
    }

    private static BlockEntityType<TileFarmControl> createFarmControlType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileFarmControl(FARM_CONTROL.get(), pos, state),
                BlockRegistration.FARM.get()
        ).build(null);
    }






    private static BlockEntityType<TileFabricator> createTileFabricatorType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileFabricator(
                        FABRICATOR.get(),
                        pos,
                        state
                ),
                BlockRegistration.FABRICATOR.get()
        ).build(null);
    }

    private static BlockEntityType<TileRaintank> createTileRaintankType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileRaintank(
                        RAINTANK.get(),
                        pos,
                        state
                ),
                BlockRegistration.RAINTANK.get()
        ).build(null);
    }

    private static BlockEntityType<TileBottler> createTileBottlerType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileBottler(
                        BOTTLER.get(),
                        pos,
                        state
                ),
                BlockRegistration.BOTTLER.get()
        ).build(null);
    }

    private static BlockEntityType<TileCarpenter> createTileCarpenterType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileCarpenter(
                        CARPENTER.get(),
                        pos,
                        state
                ),
                BlockRegistration.CARPENTER.get()
        ).build(null);
    }

    private static BlockEntityType<TileCentrifuge> createTileCentrifugeType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileCentrifuge(
                        CENTRIFUGE.get(),
                        pos,
                        state
                ),
                BlockRegistration.CENTRIFUGE.get()
        ).build(null);
    }

    private static BlockEntityType<TileFermenter> createTileFermenterType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileFermenter(
                        FERMENTER.get(),
                        pos,
                        state
                ),
                BlockRegistration.FERMENTER.get()
        ).build(null);
    }

    private static BlockEntityType<TileMoistener> createTileMoistenerType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileMoistener(
                        MOISTENER.get(),
                        pos,
                        state
                ),
                BlockRegistration.MOISTENER.get()
        ).build(null);
    }

    private static BlockEntityType<TileSqueezer> createTileSqueezerType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileSqueezer(
                        SQUEEZER.get(),
                        pos,
                        state
                ),
                BlockRegistration.SQUEEZER.get()
        ).build(null);
    }

    private static BlockEntityType<TileStill> createTileStillType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileStill(
                        STILL.get(),
                        pos,
                        state
                ),
                BlockRegistration.STILL.get()
        ).build(null);
    }

    private static BlockEntityType<TileMillRainmaker> createTileMillRainmakerType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileMillRainmaker(
                        RAINMAKER.get(),
                        pos,
                        state
                ),
                BlockRegistration.RAINMAKER.get()
        ).build(null);
    }

    private static BlockEntityType<TileAnalyzer> createTileAnalyzerType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileAnalyzer(
                        ANALYZER.get(),
                        pos,
                        state
                ),
                BlockRegistration.ANALYZER.get()
        ).build(null);
    }


    private static BlockEntityType<TileApiary> createTileApiaryType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileApiary(
                        APIARY.get(),
                        pos,
                        state
                ),
                BlockRegistration.APIARY.get()
        ).build(null);
    }

    private static BlockEntityType<TileBeeHouse> createTileBeeHouseType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileBeeHouse(
                        BEE_HOUSE.get(),
                        pos,
                        state
                ),
                BlockRegistration.BEE_HOUSE.get()
        ).build(null);
    }

    private static BlockEntityType<TileApiaristChest> createTileApiaristChestType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileApiaristChest(
                        APIARIST_CHEST.get(),
                        pos,
                        state
                ),
                BlockRegistration.BEE_CHEST.get()
        ).build(null);
    }

    private static BlockEntityType<TileArboristChest> createTileArboristChestType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileArboristChest(
                        ARBORIST_CHEST.get(),
                        pos,
                        state
                ),
                BlockRegistration.TREE_CHEST.get()
        ).build(null);
    }

    private static BlockEntityType<TileDatabase> createTileDatabaseType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileDatabase(
                        DATABASE.get(),
                        pos,
                        state
                ),
                BlockRegistration.DATABASE.get()
        ).build(null);
    }

    private static BlockEntityType<TileWorktable> createTileWorktableType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileWorktable(
                        WORKTABLE.get(),
                        pos,
                        state
                ),
                BlockRegistration.WORKTABLE.get()
        ).build(null);
    }

    private static BlockEntityType<TileLepidopteristChest> createTileLepidopteristChestType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileLepidopteristChest(
                        LEPIDOPTERIST_CHEST.get(),
                        pos,
                        state
                ),
                BlockRegistration.BUTTERFLY_CHEST.get()
        ).build(null);
    }

    private static TileAlvearyPlain createAlvearyPlain(BlockPos pos, BlockState state) {
        return new TileAlvearyPlain(ALVEARY_PLAIN.get(), pos, state);
    }

    private static TileAlvearyFan createAlvearyFan(BlockPos pos, BlockState state) {
        return new TileAlvearyFan(ALVEARY_FAN.get(), pos, state);
    }

    private static TileAlvearyHeater createAlvearyHeater(BlockPos pos, BlockState state) {
        return new TileAlvearyHeater(ALVEARY_HEATER.get(), pos, state);
    }

    private static TileAlvearyHygroregulator createAlvearyHygroregulator(BlockPos pos, BlockState state) {
        return new TileAlvearyHygroregulator(ALVEARY_HYGRO.get(), pos, state);
    }

    private static TileAlvearySieve createAlvearySieve(BlockPos pos, BlockState state) {
        return new TileAlvearySieve(ALVEARY_SIEVE.get(), pos, state);
    }

    private static TileAlvearyStabiliser createAlvearyStabiliser(BlockPos pos, BlockState state) {
        return new TileAlvearyStabiliser(ALVEARY_STABILISER.get(), pos, state);
    }

    private static TileAlvearySwarmer createAlvearySwarmer(BlockPos pos, BlockState state) {
        return new TileAlvearySwarmer(ALVEARY_SWARMER.get(), pos, state);
    }
    
    private static TileAlvearyRainShield createAlvearyRainShield(
            BlockPos pos,
            BlockState state) {
        return new TileAlvearyRainShield(ALVEARY_RAIN_SHIELD.get(), pos, state);
    }

    private static TileAlvearyLighting createAlvearyLighting(
            BlockPos pos,
            BlockState state) {
        return new TileAlvearyLighting(ALVEARY_LIGHTING.get(), pos, state);
    }
    
    private static TileAlvearyMutator createAlvearyMutator(
            BlockPos pos,
            BlockState state) {
        return new TileAlvearyMutator(ALVEARY_MUTATOR.get(), pos, state);
    }
    
    private static TileAlvearyFrame createAlvearyFrame(
            BlockPos pos,
            BlockState state) {
        return new TileAlvearyFrame(ALVEARY_FRAME.get(), pos, state);
    }
    
    private static TileAlvearyHatchery createAlvearyHatchery(
            BlockPos pos,
            BlockState state) {
        return new TileAlvearyHatchery(
                ALVEARY_HATCHERY.get(),
                pos,
                state
        );
    }
    private static TileAlvearyTransmission createAlvearyTransmission(
            BlockPos pos,
            BlockState state) {
        return new TileAlvearyTransmission(
                ALVEARY_TRANSMISSION.get(),
                pos,
                state
        );
    }
    
    private static TileAlvearyStimulator createAlvearyStimulator(
            BlockPos pos,
            BlockState state) {
        return new TileAlvearyStimulator(ALVEARY_STIMULATOR.get(), pos, state);
    }
    
    private static BlockEntityType<TileCeramic> createTileCeramicType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileCeramic(
                        TILE_CERAMIC.get(),
                        pos,
                        state
                ),
                BlockRegistration.BOTANY_CERAMIC.get()
        ).build(null);
    }

    private static BlockEntityType<TileCeramicBrick> createTileCeramicBrickType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileCeramicBrick(
                        TILE_CERAMIC_BRICK.get(),
                        pos,
                        state
                ),
                BlockRegistration.BOTANY_CERAMIC_BRICK.get()
        ).build(null);
    }

    private static BlockEntityType<TileEntityFlower> createTileFlowerType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileEntityFlower(
                        TILE_FLOWER.get(),
                        pos,
                        state
                ),
                BlockRegistration.BOTANY_FLOWER.get()
        ).build(null);
    }
    
}