
package dragonshoard.arboretum.arboriculture.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.ModelEvent;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.arboriculture.EnumVanillaWoodType;
import dragonshoard.arboretum.api.arboriculture.IWoodItemMeshDefinition;
import dragonshoard.arboretum.api.arboriculture.IWoodStateMapper;
import dragonshoard.arboretum.api.arboriculture.IWoodType;
import dragonshoard.arboretum.api.arboriculture.WoodBlockKind;
import dragonshoard.arboretum.arboriculture.IWoodTyped;
import dragonshoard.arboretum.arboriculture.blocks.BlockForestryStairs;
import dragonshoard.arboretum.core.models.WoodModelEntry;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.core.client.model.BlankModel;
import net.minecraft.world.level.block.StairBlock;

@OnlyIn(Dist.CLIENT)
public final class WoodModelBaker {

    private static final List<WoodModelEntry<?>> WOOD_MODELS =
            new ArrayList<>();

    private static final Map<IWoodTyped, IWoodStateMapper> STATE_MAPPERS =
            new IdentityHashMap<>();

    private static final Map<Item, IWoodItemMeshDefinition> ITEM_DEFINITIONS =
            new IdentityHashMap<>();

    private WoodModelBaker() {
    }

    public static <T extends Block & IWoodTyped> void registerWoodModel(
            T block,
            boolean withVariants) {

        for (WoodModelEntry<?> entry : WOOD_MODELS) {
            if (entry.woodTyped == block) {
                return;
            }
        }

        WOOD_MODELS.add(new WoodModelEntry<>(block, withVariants));
    }

    public static void registerStateMapper(
            IWoodTyped block,
            IWoodStateMapper mapper) {

        STATE_MAPPERS.put(block, mapper);
    }

    public static void registerItemModel(
            Item item,
            IWoodItemMeshDefinition definition) {

        ITEM_DEFINITIONS.put(item, definition);

        ItemStack stack = new ItemStack(item);
        ModelResourceLocation defaultLocation =
                definition.getDefaultModelLocation(stack);

        dragonshoard.arboretum.core.models.ModelManager.getInstance().registerItemModel(
                item,
                0,
                defaultLocation.getNamespace(),
                defaultLocation.getPath()
        );
    }

    public static void bakeModels(ModelEvent.ModifyBakingResult event) {
    	Map<ResourceLocation, BakedModel> models = event.getModels();

        for (WoodModelEntry<?> entry : WOOD_MODELS) {
            bakeBlockModels(entry, models);
            bakeItemModels(entry, models);
        }
    }

    private static void bakeBlockModels(
            WoodModelEntry<?> entry,
            Map<ResourceLocation, BakedModel> models) {

        IWoodTyped woodBlock = entry.woodTyped;
        IWoodStateMapper mapper = STATE_MAPPERS.get(woodBlock);

        if (mapper == null) {
            return;
        }

        Block block = (Block) woodBlock;

        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            IWoodType woodType = getWoodType(woodBlock, state, entry.withVariants);

            ModelResourceLocation sourceModelLocation =
                    mapper.getDefaultModelResourceLocation(state);

            // The baking-result map is keyed by model ResourceLocations.
            // Strip the blockstate variant from the mapper's legacy
            // ModelResourceLocation before looking up the shared model.
            ResourceLocation sourceLocation = new ResourceLocation(
                    sourceModelLocation.getNamespace(),
                    sourceModelLocation.getPath()
            );

            BakedModel sourceModel = models.get(sourceLocation);

            if (sourceModel == null) {
                continue;
            }

            ModelResourceLocation targetModelLocation =
                    mapper.getModelLocation(state);

            ResourceLocation targetLocation = new ResourceLocation(
                    targetModelLocation.getNamespace(),
                    targetModelLocation.getPath()
            );

            BakedModel retexturedModel = bakeRetexturedModel(
                    models,
                    targetLocation,
                    sourceModel,
                    woodType,
                    woodBlock.getBlockKind()
            );

            /*
             * The generated per-wood model has no JSON model for Minecraft
             * to rotate during the initial blockstate bake. Replacing the
             * state entry with the shared, unrotated source consequently
             * discards the facing, half, and corner transforms.
             *
             * Reuse the corresponding already-baked acacia stair state.
             * Its quads already contain Minecraft's blockstate transforms;
             * wrapping those quads changes only the wood texture.
             */
            if (woodBlock.getBlockKind() == WoodBlockKind.STAIRS) {
                BakedModel transformedSourceModel =
                        getTransformedStairTemplate(state, models);

                models.put(
                        BlockModelShaper.stateToModelLocation(state),
                        transformedSourceModel != null
                                ? new RetexturedBakedModel(
                                        transformedSourceModel,
                                        getTextureReplacements(
                                                woodType,
                                                woodBlock.getBlockKind()
                                        )
                                )
                                : retexturedModel
                );
            } else {
                // Doors, fences, planks, and other wood blocks do not have
                // stair properties. Keep their normal shared-model baking.
                models.put(
                        BlockModelShaper.stateToModelLocation(state),
                        retexturedModel
                );
            }
        }
    }

    /**
     * Finds the static Forestry acacia stair model baked for the same state.
     * The original acacia resources provide the vanilla facing, half, and
     * straight/inner/outer transforms for every Arboretum stair block.
     */
    private static BakedModel getTransformedStairTemplate(
            BlockState state,
            Map<ResourceLocation, BakedModel> models) {

        for (var stairObject : BlockRegistration.STAIRS) {
            BlockForestryStairs<?> template = stairObject.get();

            if (!"acacia".equals(template.getWoodType(0).getSerializedName())) {
                continue;
            }

            BlockState templateState = template.defaultBlockState()
                    .setValue(StairBlock.FACING, state.getValue(StairBlock.FACING))
                    .setValue(StairBlock.HALF, state.getValue(StairBlock.HALF))
                    .setValue(StairBlock.SHAPE, state.getValue(StairBlock.SHAPE))
                    .setValue(StairBlock.WATERLOGGED, state.getValue(StairBlock.WATERLOGGED));

            return models.get(BlockModelShaper.stateToModelLocation(templateState));
        }

        return null;
    }

    private static void bakeItemModels(
            WoodModelEntry<?> entry,
            Map<ResourceLocation, BakedModel> models) {

        IWoodTyped woodBlock = entry.woodTyped;
        Block block = (Block) woodBlock;
        Item item = block.asItem();
        
        IWoodItemMeshDefinition definition = ITEM_DEFINITIONS.get(item);

        if (definition == null) {
            return;
        }

        ItemStack sampleStack = new ItemStack(item);

        ModelResourceLocation sourceLocation =
                woodBlock.getBlockKind() == WoodBlockKind.STAIRS
                        ? new ModelResourceLocation(
                                new ResourceLocation("arboretum", "stairs"),
                                "inventory"
                        )
                        : woodBlock.getBlockKind() == WoodBlockKind.DOOR
                                ? new ModelResourceLocation(
                                        new ResourceLocation("arboretum", "door"),
                                        "inventory"
                                )
                                : definition.getDefaultModelLocation(sampleStack);

        BakedModel sourceModel = models.get(sourceLocation);

        if (sourceModel == null) {
            return;
        }

        Map<IWoodType, BakedModel> variants = new HashMap<>();

        for (IWoodType woodType : woodBlock.getWoodTypes()) {
            int metadata = findMetadata(woodBlock, woodType);

            ItemStack stack = new ItemStack(item);
            stack.setDamageValue(metadata);

            ModelResourceLocation targetLocation;

            if (woodBlock.getBlockKind() == WoodBlockKind.STAIRS
                    || woodBlock.getBlockKind() == WoodBlockKind.DOOR) {
                targetLocation = new ModelResourceLocation(
                        BuiltInRegistries.ITEM.getKey(item),
                        "inventory"
                );
            } else {
                targetLocation = getItemModelLocation(woodBlock, woodType);
            }

            Map<ResourceLocation, ResourceLocation> replacements =
                    getTextureReplacements(
                            woodType,
                            woodBlock.getBlockKind()
                    );

            BakedModel variantModel =
                    new RetexturedBakedModel(sourceModel, replacements);

            models.put(targetLocation, variantModel);
            variants.put(woodType, variantModel);
        }

        // Each migrated stair has its own item and its own baked model.
        // Do not replace the shared source model: later stair registrations
        // would otherwise overwrite the previous stair's item variant.
        if (woodBlock.getBlockKind() != WoodBlockKind.STAIRS
                && woodBlock.getBlockKind() != WoodBlockKind.DOOR) {
            models.put(
                    sourceLocation,
                    new WoodItemBakedModel(sourceModel, woodBlock, variants)
            );
        }
    }
    
    /*
     * Both world blocks and inventory items go through the same Forestry
     * wood-texture replacement path. Their source/target model locations
     * differ, but the texture mapping and baked-model wrapper are shared.
     */
    private static BakedModel bakeRetexturedModel(
            Map<ResourceLocation, BakedModel> models,
            ResourceLocation targetLocation,
            BakedModel sourceModel,
            IWoodType woodType,
            WoodBlockKind kind) {

        Map<ResourceLocation, ResourceLocation> replacements =
                getTextureReplacements(woodType, kind);

        BakedModel retexturedModel =
                new RetexturedBakedModel(sourceModel, replacements);

        models.put(targetLocation, retexturedModel);
        return retexturedModel;
    }

    private static IWoodType getWoodType(
            IWoodTyped woodBlock,
            BlockState state,
            boolean withVariants) {

        if (withVariants) {
            for (Comparable<?> value : state.getValues().values()) {
                if (value instanceof IWoodType woodType) {
                    return woodType;
                }
            }
        }

        return woodBlock.getWoodType(0);
    }

    private static int findMetadata(
            IWoodTyped woodBlock,
            IWoodType targetType) {

        for (int metadata = 0; metadata < 256; metadata++) {
            if (targetType.equals(woodBlock.getWoodType(metadata))) {
                return metadata;
            }
        }

        return 0;
    }

    private static ModelResourceLocation getItemModelLocation(
            IWoodTyped woodBlock,
            IWoodType woodType) {

        WoodBlockKind kind = woodBlock.getBlockKind();
        String woodName = woodType.getSerializedName();

        if (woodType instanceof EnumVanillaWoodType) {
            return new ModelResourceLocation(
                    new ResourceLocation(
                            "minecraft",
                            woodName + "_" + kind.getName()
                    ),
                    "inventory"
            );
        }

        ResourceLocation blockLocation =
                BuiltInRegistries.BLOCK.getKey((Block) woodBlock);

        return new ModelResourceLocation(
                new ResourceLocation(
                        blockLocation.getNamespace(),
                        "arboriculture/" + kind.getName() + "/" + woodName
                ),
                "inventory"
        );
    }

    private static Map<ResourceLocation, ResourceLocation> getTextureReplacements(
            IWoodType woodType,
            WoodBlockKind kind) {

        Map<String, String> textures =
                WoodTextureManager.getTextures(woodType, kind);

        Map<ResourceLocation, ResourceLocation> replacements =
                new HashMap<>();

        String plank = getTexture(
                textures,
                woodType.getPlankTexture(),
                "all",
                "side",
                "texture",
                "top",
                "bottom"
        );

        String doorLower = getTexture(
                textures,
                woodType.getDoorLowerTexture(),
                "bottom"
        );

        String doorUpper = getTexture(
                textures,
                woodType.getDoorUpperTexture(),
                "top"
        );

        switch (kind) {
            case PLANKS:
            case SLAB:
            case FENCE:
            case FENCE_GATE:
            case STAIRS:
                addReplacement(
                        replacements,
                        "arboretum:block/wood/planks.acacia",
                        plank
                );
                addReplacement(
                        replacements,
                        "minecraft:block/acacia_planks",
                        plank
                );
                break;

            case DOOR:
                // All door models use the original complete door textures.
                // Additional wood species temporarily share acacia textures
                // until their plank-and-overlay textures are generated.
                addReplacement(
                        replacements,
                        "arboretum:item/doors/acacia",
                        getDoorItemTexture(woodType)
                );
                addReplacement(
                        replacements,
                        "arboretum:block/doors/acacia_lower",
                        doorLower
                );
                addReplacement(
                        replacements,
                        "arboretum:block/doors/acacia_upper",
                        doorUpper
                );
                break;
        }

        return replacements;
    }

    private static String getDoorItemTexture(IWoodType woodType) {
        if (woodType instanceof dragonshoard.arboretum.api.arboriculture.EnumForestryWoodType forestryWood
                && forestryWood.usesAdditionalWoodTextures()) {
            // Additional tree species do not have dedicated door item sprites.
            // Keep the complete door silhouette instead of substituting a
            // square plank texture.
            return "arboretum:item/doors/acacia";
        }

        return "arboretum:item/doors/" + woodType.getSerializedName();
    }

    private static String getTexture(
            Map<String, String> textures,
            String fallback,
            String... keys) {

        for (String key : keys) {
            String texture = textures.get(key);

            if (texture != null) {
                return texture;
            }
        }

        return fallback;
    }

    private static void addReplacement(
            Map<ResourceLocation, ResourceLocation> replacements,
            String source,
            String target) {

        ResourceLocation sourceLocation = ResourceLocation.tryParse(source);
        ResourceLocation targetLocation = ResourceLocation.tryParse(target);

        if (sourceLocation != null && targetLocation != null) {
            replacements.put(sourceLocation, targetLocation);
        }
    }

    private static class RetexturedBakedModel extends BlankModel {

        protected final BakedModel sourceModel;
        private final Map<ResourceLocation, ResourceLocation> replacements;

        protected RetexturedBakedModel(
                BakedModel sourceModel,
                Map<ResourceLocation, ResourceLocation> replacements) {

            this.sourceModel = sourceModel;
            this.replacements = replacements;
        }

        @Override
        public List<BakedQuad> getQuads(
                @Nullable BlockState state,
                @Nullable Direction side,
                RandomSource random) {

            List<BakedQuad> sourceQuads =
                    sourceModel.getQuads(state, side, random);

            if (sourceQuads.isEmpty() || replacements.isEmpty()) {
                return sourceQuads;
            }

            List<BakedQuad> result = new ArrayList<>(sourceQuads.size());

            for (BakedQuad quad : sourceQuads) {
                result.add(retextureQuad(quad));
            }

            return result;
        }

        private BakedQuad retextureQuad(BakedQuad quad) {
            TextureAtlasSprite oldSprite = quad.getSprite();

            ResourceLocation targetLocation =
                    replacements.get(oldSprite.contents().name());

            if (targetLocation == null) {
                return quad;
            }

            TextureAtlasSprite newSprite =
                    Minecraft.getInstance()
                            .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                            .apply(targetLocation);

            if (newSprite.contents().name().equals(
                    MissingTextureAtlasSprite.getLocation())) {
                return quad;
            }

            int[] vertices = quad.getVertices().clone();

            /*
             * DefaultVertexFormat.BLOCK has eight integers per vertex.
             * UV0 begins at integer offset four.
             */
            final int vertexStride = 8;
            final int uvOffset = 4;

            float oldUSize = oldSprite.getU1() - oldSprite.getU0();
            float oldVSize = oldSprite.getV1() - oldSprite.getV0();

            float newUSize = newSprite.getU1() - newSprite.getU0();
            float newVSize = newSprite.getV1() - newSprite.getV0();

            for (int vertex = 0; vertex < 4; vertex++) {
                int index = vertex * vertexStride + uvOffset;

                float oldU = Float.intBitsToFloat(vertices[index]);
                float oldV = Float.intBitsToFloat(vertices[index + 1]);

                float normalizedU =
                        (oldU - oldSprite.getU0()) / oldUSize;

                float normalizedV =
                        (oldV - oldSprite.getV0()) / oldVSize;

                float newU =
                        newSprite.getU0() + normalizedU * newUSize;

                float newV =
                        newSprite.getV0() + normalizedV * newVSize;

                vertices[index] = Float.floatToRawIntBits(newU);
                vertices[index + 1] = Float.floatToRawIntBits(newV);
            }

            return new BakedQuad(
                    vertices,
                    quad.getTintIndex(),
                    quad.getDirection(),
                    newSprite,
                    quad.isShade()
            );
        }

        @Override
        public TextureAtlasSprite getParticleIcon() {
            TextureAtlasSprite oldSprite = sourceModel.getParticleIcon();

            ResourceLocation target =
                    replacements.get(oldSprite.contents().name());

            if (target == null) {
                return oldSprite;
            }

            return Minecraft.getInstance()
                    .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(target);
        }

        @Override
        public boolean useAmbientOcclusion() {
            return sourceModel.useAmbientOcclusion();
        }

        @Override
        public boolean isGui3d() {
            return sourceModel.isGui3d();
        }

        @Override
        public boolean usesBlockLight() {
            return sourceModel.usesBlockLight();
        }

        @Override
        public boolean isCustomRenderer() {
            return sourceModel.isCustomRenderer();
        }

        @Override
        public ItemTransforms getTransforms() {
            return sourceModel.getTransforms();
        }

        @Override
        public ItemOverrides getOverrides() {
            return sourceModel.getOverrides();
        }
    }

    private static final class WoodItemBakedModel
            extends RetexturedBakedModel {

        private final ItemOverrides overrides;

        private WoodItemBakedModel(
                BakedModel sourceModel,
                IWoodTyped woodBlock,
                Map<IWoodType, BakedModel> variants) {

            super(sourceModel, Collections.emptyMap());

            this.overrides = new WoodItemOverrides(
                    sourceModel,
                    woodBlock,
                    variants
            );
        }

        @Override
        public ItemOverrides getOverrides() {
            return overrides;
        }
    }

    private static final class WoodItemOverrides extends ItemOverrides {

        private final BakedModel fallback;
        private final IWoodTyped woodBlock;
        private final Map<IWoodType, BakedModel> variants;

        private WoodItemOverrides(
                BakedModel fallback,
                IWoodTyped woodBlock,
                Map<IWoodType, BakedModel> variants) {

            super();

            this.fallback = fallback;
            this.woodBlock = woodBlock;
            this.variants = variants;
        }

        @Override
        public BakedModel resolve(
                BakedModel originalModel,
                ItemStack stack,
                @Nullable net.minecraft.client.multiplayer.ClientLevel level,
                @Nullable LivingEntity entity,
                int seed) {

            IWoodType woodType =
                    woodBlock.getWoodType(stack.getDamageValue());

            return variants.getOrDefault(woodType, fallback);
        }
    }
}
