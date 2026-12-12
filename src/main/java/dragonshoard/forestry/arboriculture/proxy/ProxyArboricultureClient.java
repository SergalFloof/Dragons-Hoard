
package dragonshoard.forestry.arboriculture.proxy;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.world.level.FoliageColor;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.resources.model.ModelResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.arboriculture.IWoodItemMeshDefinition;
import dragonshoard.forestry.api.arboriculture.IWoodStateMapper;

import dragonshoard.forestry.arboriculture.IWoodTyped;
import dragonshoard.forestry.arboriculture.blocks.BlockArbLog;
import dragonshoard.forestry.arboriculture.blocks.BlockDecorativeLeaves;
import dragonshoard.forestry.arboriculture.blocks.BlockDefaultLeaves;
import dragonshoard.forestry.arboriculture.blocks.BlockDefaultLeavesFruit;
import dragonshoard.forestry.arboriculture.blocks.BlockForestryStairs;
import dragonshoard.forestry.arboriculture.blocks.WoodTypeStateMapper;
import dragonshoard.forestry.arboriculture.models.ModelDecorativeLeaves;
import dragonshoard.forestry.arboriculture.models.ModelDefaultLeaves;
import dragonshoard.forestry.arboriculture.models.ModelDefaultLeavesFruit;
import dragonshoard.forestry.arboriculture.models.ModelLeaves;
import dragonshoard.forestry.arboriculture.models.WoodModelBaker;
import dragonshoard.forestry.core.models.BlockModelEntry;
import dragonshoard.forestry.core.models.ModelManager;
import dragonshoard.forestry.core.models.WoodModelEntry;

import dragonshoard.forestry.registration.BlockRegistration;

@OnlyIn(Dist.CLIENT)
public class ProxyArboricultureClient extends ProxyArboriculture {

    private static final Set<WoodModelEntry<?>> woodModelEntries =
            new HashSet<>();

    private static final Map<IWoodTyped, IWoodStateMapper> stateMappers =
            new HashMap<>();

    private static final Map<Item, IWoodItemMeshDefinition> shapers =
            new HashMap<>();

    @Override
    public void initializeModels() {

        // Forestry leaves use cutout rendering for their transparent textures.
        ItemBlockRenderTypes.setRenderLayer(
                BlockRegistration.LEAVES.get(),
                RenderType.cutoutMipped()
        );
        BlockRegistration.LEAVES_DEFAULT.forEach(block ->
                ItemBlockRenderTypes.setRenderLayer(
                        block.get(), RenderType.cutoutMipped()
                )
        );
        BlockRegistration.LEAVES_DEFAULT_FRUIT.forEach(block ->
                ItemBlockRenderTypes.setRenderLayer(
                        block.get(), RenderType.cutoutMipped()
                )
        );
        BlockRegistration.LEAVES_DECORATIVE.forEach(block ->
                ItemBlockRenderTypes.setRenderLayer(
                        block.get(), RenderType.cutoutMipped()
                )
        );

        // Forestry leaves
        BlockModelEntry leavesEntry = new BlockModelEntry(
                new net.minecraft.resources.ResourceLocation(
                        "forestry", "leaves"),
                new ModelResourceLocation(
                        new net.minecraft.resources.ResourceLocation(
                                "forestry", "leaves"),
                        "inventory"
                ),
                new ModelLeaves(),
                BlockRegistration.LEAVES.get()
        );

        ModelManager.getInstance().registerCustomBlockModel(leavesEntry);

        // Decorative leaves
        for (var leavesObject : BlockRegistration.LEAVES_DECORATIVE) {
            BlockDecorativeLeaves leaves = leavesObject.get();

            String path = "leaves.decorative." + leaves.getBlockNumber();

            registerLeavesModel(
                    path,
                    leaves,
                    new ModelDecorativeLeaves()
            );
        }

        // Default leaves
        for (var leavesObject : BlockRegistration.LEAVES_DEFAULT) {
            BlockDefaultLeaves leaves = leavesObject.get();

            String path = "leaves.default." + leaves.getBlockNumber();

            registerLeavesModel(
                    path,
                    leaves,
                    new ModelDefaultLeaves()
            );
        }

        // Default fruit leaves
        for (var leavesObject : BlockRegistration.LEAVES_DEFAULT_FRUIT) {
            BlockDefaultLeavesFruit leaves = leavesObject.get();

            String path = "leaves.default.fruit." + leaves.getBlockNumber();

            registerLeavesModel(
                    path,
                    leaves,
                    new ModelDefaultLeavesFruit()
            );
        }
        
     // Regular Forestry logs
        for (var logObject : BlockRegistration.LOGS) {
            registerLogModels(logObject.get());
        }

        // Fireproof Forestry logs
        for (var logObject : BlockRegistration.LOGS_FIREPROOF) {
            registerLogModels(logObject.get());
        }

        // Double slabs need their wood models registered.
        for (var slabObject : BlockRegistration.SLABS_DOUBLE) {
            registerWoodModel(slabObject.get(), true);
        }

        for (var slabObject : BlockRegistration.SLABS_DOUBLE_FIREPROOF) {
            registerWoodModel(slabObject.get(), true);
        }

        // New Forestry woods share the legacy door geometry. Their blockstate
        // entries point at per-wood model IDs, which are retextured from the
        // shared lower/upper and left/right-hinge source models during baking.
        for (var doorObject : BlockRegistration.DOORS) {
            var door = doorObject.get();
            registerWoodModel(door, false);

            var woodType = door.getWoodType(0);
            if (woodType.usesAdditionalWoodTextures()) {
                registerWoodStateMapper(door, new IWoodStateMapper() {
                    private String modelSuffix(BlockState state) {
                        boolean upper = state.getValue(DoorBlock.HALF)
                                == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER;
                        boolean rightHinge = state.getValue(DoorBlock.HINGE)
                                == DoorHingeSide.RIGHT;
                        if (state.getValue(DoorBlock.OPEN)) {
                            rightHinge = !rightHinge;
                        }
                        return "door_" + (upper ? "top" : "bottom")
                                + (rightHinge ? "_rh" : "");
                    }

                    @Override
                    public ModelResourceLocation getDefaultModelResourceLocation(BlockState state) {
                        return new ModelResourceLocation(
                                new ResourceLocation("forestry",
                                        "block/arboriculture/" + modelSuffix(state)),
                                "normal"
                        );
                    }

                    @Override
                    public ModelResourceLocation getModelLocation(BlockState state) {
                        return new ModelResourceLocation(
                                new ResourceLocation("forestry",
                                        "block/arboriculture/doors/" + woodType.getName()
                                                + "_" + modelSuffix(state)),
                                "normal"
                        );
                    }
                });
            }

            registerWoodMeshDefinition(
                    door.asItem(),
                    stack -> new ModelResourceLocation(
                            BuiltInRegistries.ITEM.getKey(stack.getItem()),
                            "inventory"
                    )
            );
        }

        // Individually registered wood stairs use shared Forestry geometry,
        // with a separately baked model for each registered wood type.
        for (var stairsObject : BlockRegistration.STAIRS) {
            var stairs = stairsObject.get();
            registerWoodModel(stairs, false);
            registerStairsStateMapper(stairs);
            registerWoodMeshDefinition(
                    stairs.asItem(),
                    stack -> new ModelResourceLocation(
                            BuiltInRegistries.ITEM.getKey(stack.getItem()),
                            "inventory"
                    )
            );
        }

        for (var stairsObject : BlockRegistration.STAIRS_FIREPROOF) {
            var stairs = stairsObject.get();
            registerWoodModel(stairs, false);
            registerStairsStateMapper(stairs);
            registerWoodMeshDefinition(
                    stairs.asItem(),
                    stack -> new ModelResourceLocation(
                            BuiltInRegistries.ITEM.getKey(stack.getItem()),
                            "inventory"
                    )
            );
        }

        for (var stairsObject : BlockRegistration.STAIRS_VANILLA_FIREPROOF) {
            var stairs = stairsObject.get();
            registerWoodModel(stairs, false);
            registerStairsStateMapper(stairs);
            registerWoodMeshDefinition(
                    stairs.asItem(),
                    stack -> new ModelResourceLocation(
                            BuiltInRegistries.ITEM.getKey(stack.getItem()),
                            "inventory"
                    )
            );
        }
    }
    
    private void registerStairsStateMapper(BlockForestryStairs<?> stairs) {
        registerWoodStateMapper(stairs, new IWoodStateMapper() {
            private String modelSuffix(BlockState state) {
                StairsShape shape = state.getValue(
                        net.minecraft.world.level.block.StairBlock.SHAPE
                );

                return switch (shape) {
                    case STRAIGHT -> "_stairs";
                    case INNER_LEFT, INNER_RIGHT -> "_stairs_inner";
                    case OUTER_LEFT, OUTER_RIGHT -> "_stairs_outer";
                };
            }

            @Override
            public ModelResourceLocation getDefaultModelResourceLocation(BlockState state) {
                String model = switch (state.getValue(
                        net.minecraft.world.level.block.StairBlock.SHAPE
                )) {
                    case STRAIGHT -> "stairs";
                    case INNER_LEFT, INNER_RIGHT -> "stairs_inner";
                    case OUTER_LEFT, OUTER_RIGHT -> "stairs_outer";
                };

                return new ModelResourceLocation(
                        new ResourceLocation(
                                "forestry",
                                "block/arboriculture/" + model
                        ),
                        "normal"
                );
            }

            @Override
            public ModelResourceLocation getModelLocation(BlockState state) {
                ResourceLocation blockId =
                        BuiltInRegistries.BLOCK.getKey(stairs);

                return new ModelResourceLocation(
                        new ResourceLocation(
                                "forestry",
                                "block/arboriculture/stairs/"
                                        + blockId.getPath()
                                        + modelSuffix(state)
                        ),
                        "normal"
                );
            }
        });
    }

    private void registerLogModels(BlockArbLog log) {
        registerWoodModel(log, false);

        registerWoodStateMapper(log, new IWoodStateMapper() {
            @Override
            public ModelResourceLocation getModelLocation(BlockState state) {
                ResourceLocation blockId =
                        BuiltInRegistries.BLOCK.getKey(log);

                return new ModelResourceLocation(
                        new ResourceLocation(
                                "forestry",
                                "block/" + blockId.getPath()
                        ),
                        "normal"
                );
            }

            @Override
            public ModelResourceLocation getDefaultModelResourceLocation(
                    BlockState state) {

                // Individual Forestry log blockstates reference the
                // acacia log model as their shared geometry/texture template.
                // The older arboriculture/log model belongs to the legacy
                // blockstate and is not guaranteed to be baked when only the
                // individually registered log blocks are present.
                return new ModelResourceLocation(
                        new ResourceLocation(
                                "forestry",
                                "block/acacia_log"
                        ),
                        "normal"
                );
            }
        });

        registerWoodMeshDefinition(
                log.asItem(),
                stack -> new ModelResourceLocation(
                        BuiltInRegistries.ITEM.getKey(stack.getItem()),
                        "inventory"
                )
        );
    }

    private void registerLeavesModel(
            String path,
            Block block,
            net.minecraft.client.resources.model.BakedModel model) {

        net.minecraft.resources.ResourceLocation location =
                new net.minecraft.resources.ResourceLocation(
                        "forestry", path
                );

        // Multipart blockstates reference a model ResourceLocation directly,
        // not a ModelResourceLocation with a #normal variant.
        net.minecraft.resources.ResourceLocation blockModelLocation = location;

        // Blockstate JSON uses the dotted custom model path above, but the
        // inventory model is looked up by the registered block-item ID,
        // whose path uses underscores (for example leaves_default_0).
        net.minecraft.resources.ResourceLocation itemLocation =
                BuiltInRegistries.ITEM.getKey(block.asItem());

        ModelResourceLocation itemModelLocation =
                new ModelResourceLocation(itemLocation, "inventory");

        BlockModelEntry entry = new BlockModelEntry(
                blockModelLocation,
                itemModelLocation,
                model,
                block
        );

        ModelManager.getInstance().registerCustomBlockModel(entry);
    }

    public static void registerWoodMeshDefinition(
            Item item,
            IWoodItemMeshDefinition definition) {

        WoodModelBaker.registerItemModel(item, definition);
    }

    public static void registerWoodStateMapper(
            Block block,
            IWoodStateMapper stateMapper) {

        if (block instanceof IWoodTyped woodTyped) {
            WoodModelBaker.registerStateMapper(woodTyped, stateMapper);
        }
    }

    @Override
    public <T extends Block & IWoodTyped> void registerWoodModel(
            T woodTyped,
            boolean withVariants) {

        WoodModelBaker.registerWoodModel(woodTyped, withVariants);
    }

    @Override
    public int getFoliageColorBasic() {
        return FoliageColor.getDefaultColor();
    }

    @Override
    public int getFoliageColorBirch() {
        return FoliageColor.getBirchColor();
    }

    @Override
    public int getFoliageColorPine() {
        return FoliageColor.getEvergreenColor();
    }
    
    
}
