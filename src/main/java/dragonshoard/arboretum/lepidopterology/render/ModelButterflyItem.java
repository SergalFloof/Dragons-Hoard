 
package dragonshoard.arboretum.lepidopterology.render;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import javax.annotation.Nullable;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mojang.logging.LogUtils;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleFloat;
import dragonshoard.arboretum.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.arboretum.api.lepidopterology.IAlleleButterflySpecies;
import dragonshoard.arboretum.core.genetics.Genome;

import org.slf4j.Logger;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;

@OnlyIn(Dist.CLIENT)
public final class ModelButterflyItem {

    private static final Logger LOGGER = LogUtils.getLogger();

    private ModelButterflyItem() {
    }

    private static final Cache<ButterflyModelKey, BakedModel> CACHE =
            CacheBuilder.newBuilder()
                    .expireAfterAccess(1, TimeUnit.MINUTES)
                    .build();

    /** Clear baked sprites whenever Minecraft rebuilds its model atlas. */
    public static void clearCache() {
        CACHE.invalidateAll();
    }

    /**
     * Geometry loader registered by ProxyLepidopterologyClient.
     */
    public static final class Loader
            implements IGeometryLoader<ButterflyGeometry> {

        public static final Loader INSTANCE = new Loader();

        private Loader() {
        }

        @Override
        public ButterflyGeometry read(
                JsonObject jsonObject,
                JsonDeserializationContext deserializationContext
        ) throws JsonParseException {

            JsonObject modelJson = jsonObject.deepCopy();

            // The loader property belongs to Forge's geometry system,
            // not to the vanilla BlockModel deserializer.
            modelJson.remove("loader");

            return new ButterflyGeometry(
                    BlockModel.fromString(modelJson.toString())
            );
        }
    }

    /**
     * Unbaked butterfly geometry.
     */
    private static final class ButterflyGeometry
            implements IUnbakedGeometry<ButterflyGeometry> {

        private final BlockModel model;

        private ButterflyGeometry(BlockModel model) {
            this.model = model;
        }

        @Override
        public void resolveParents(
                java.util.function.Function<ResourceLocation, UnbakedModel> modelGetter,
                IGeometryBakingContext context
        ) {
            model.resolveParents(modelGetter);
        }

        @Override
        public BakedModel bake(
                IGeometryBakingContext context,
                ModelBaker baker,
                java.util.function.Function<Material, TextureAtlasSprite> spriteGetter,
                ModelState modelState,
                ItemOverrides overrides,
                ResourceLocation modelLocation
        ) {
            BakedModel baseModel = model.bake(
                    baker,
                    model,
                    spriteGetter,
                    modelState,
                    modelLocation,
                    true
            );

            /*
             * Bake every species variant during the ModelBakery pass. The
             * supplied spriteGetter is valid here and resolves Material
             * entries from the block atlas. Do not retain ModelBaker or
             * spriteGetter for ItemOverrides.resolve(), which runs later.
             */
            Map<String, BakedModel> speciesModels = new HashMap<>();

            for (IAllele allele : AlleleManager.alleleRegistry
                    .getRegisteredAlleles(EnumButterflyChromosome.SPECIES)) {
                if (!(allele instanceof IAlleleButterflySpecies species)) {
                    continue;
                }

                ResourceLocation texture = resolveSpeciesTexture(species);
                if (!textureFileExists(
                        Minecraft.getInstance().getResourceManager(),
                        texture
                )) {
                    LOGGER.warn(
                            "Butterfly item texture resource is missing for species '{}': {}",
                            species.getUID(),
                            texture
                    );
                }

                TextureAtlasSprite speciesSprite = spriteGetter.apply(
                        new Material(TextureAtlas.LOCATION_BLOCKS, texture)
                );

                Function<Material, TextureAtlasSprite> speciesSpriteGetter =
                        material -> speciesSprite;

                BakedModel speciesModel = model.bake(
                        baker,
                        model,
                        speciesSpriteGetter,
                        modelState,
                        modelLocation,
                        true
                );

                speciesModels.put(species.getUID(), speciesModel);
            }

            LOGGER.info(
                    "Baked {} butterfly and moth item texture variants",
                    speciesModels.size()
            );

            return new ButterflyBakedModel(
                    baseModel,
                    new ButterflyItemOverrides(speciesModels)
            );
        }

        /**
         * Use the exact texture identifier supplied by the species
         * definition. All active butterfly and moth definitions have a
         * matching PNG and are listed by the texture stitcher model.
         */
        private ResourceLocation resolveSpeciesTexture(
                IAlleleButterflySpecies species
        ) {
            return new ResourceLocation(species.getItemTexture());
        }

        /**
         * ResourceManager expects the physical resource path, including the
         * textures/ directory and .png extension. A model texture location
         * does not include either of those.
         */
        private boolean textureFileExists(
                net.minecraft.server.packs.resources.ResourceManager resources,
                ResourceLocation texture
        ) {
            ResourceLocation file = new ResourceLocation(
                    texture.getNamespace(),
                    "textures/" + texture.getPath() + ".png"
            );
            return resources.getResource(file).isPresent();
        }


    }

    /**
     * Resolves the butterfly genome and selects its species-specific model.
     */
    private static final class ButterflyItemOverrides extends ItemOverrides {

        private final Map<String, BakedModel> speciesModels;

        private ButterflyItemOverrides(
                Map<String, BakedModel> speciesModels
        ) {
            this.speciesModels = Map.copyOf(speciesModels);
        }

        @Override
        public BakedModel resolve(
                BakedModel originalModel,
                ItemStack stack,
                @Nullable ClientLevel level,
                @Nullable LivingEntity entity,
                int seed
        ) {
            if (stack.isEmpty()) {
                return originalModel;
            }

            IAlleleButterflySpecies species = Genome.getAllele(
                    stack,
                    EnumButterflyChromosome.SPECIES,
                    true,
                    IAlleleButterflySpecies.class
            );

            IAlleleFloat size = Genome.getAllele(
                    stack,
                    EnumButterflyChromosome.SIZE,
                    true,
                    IAlleleFloat.class
            );

            if (species == null || size == null) {
                return originalModel;
            }

            float sizeValue = size.getValue();

            ButterflyModelKey key = new ButterflyModelKey(
                    species.getUID(),
                    Float.floatToIntBits(sizeValue)
            );

            BakedModel speciesModel = speciesModels.get(species.getUID());
            if (speciesModel == null) {
                LOGGER.warn(
                        "No pre-baked butterfly item model exists for species '{}'",
                        species.getUID()
                );
                return originalModel;
            }

            BakedModel sizedModel = CACHE.getIfPresent(key);
            if (sizedModel == null) {
                float scale = 1.0F / 16.0F;

                sizedModel = new SizedButterflyBakedModel(
                        new dragonshoard.core.client.model.TRSRBakedModel(
                                speciesModel,
                                -0.03125F,
                                0.25F - sizeValue * 0.37F,
                                -0.03125F + sizeValue * scale,
                                sizeValue * 1.4F
                        ),
                        sizeValue
                );

                CACHE.put(key, sizedModel);
            }

            return sizedModel;
        }
    }

    private record ButterflyModelKey(String speciesUid, int sizeBits) {
    }

    /**
     * Delegates normal model rendering while providing the genome overrides.
     */
    private static class ButterflyBakedModel implements BakedModel {

        protected final BakedModel original;
        private final ItemOverrides overrides;

        private ButterflyBakedModel(
                BakedModel original,
                ItemOverrides overrides
        ) {
            this.original = original;
            this.overrides = overrides;
        }

        @Override
        public java.util.List<BakedQuad> getQuads(
                @Nullable BlockState state,
                @Nullable Direction side,
                RandomSource random
        ) {
            return original.getQuads(state, side, random);
        }

        @Override
        public boolean useAmbientOcclusion() {
            return original.useAmbientOcclusion();
        }

        @Override
        public boolean isGui3d() {
            return original.isGui3d();
        }

        @Override
        public boolean usesBlockLight() {
            return original.usesBlockLight();
        }

        @Override
        public boolean isCustomRenderer() {
            return original.isCustomRenderer();
        }

        @Override
        public TextureAtlasSprite getParticleIcon() {
            return original.getParticleIcon();
        }

        @Override
        public ItemTransforms getTransforms() {
            return original.getTransforms();
        }

        @Override
        public ItemOverrides getOverrides() {
            return overrides;
        }

        @Override
        public BakedModel applyTransform(
                net.minecraft.world.item.ItemDisplayContext transformType,
                PoseStack poseStack,
                boolean applyLeftHandTransform
        ) {
            return original.applyTransform(
                    transformType,
                    poseStack,
                    applyLeftHandTransform
            );
        }
    }

    /**
     * Applies the original size-dependent item positioning.
     */
    private static final class SizedButterflyBakedModel
            extends ButterflyBakedModel {

        private final float size;

        private SizedButterflyBakedModel(
                BakedModel original,
                float size
        ) {
            super(original, ItemOverrides.EMPTY);
            this.size = size;
        }

        @Override
        public BakedModel applyTransform(
                net.minecraft.world.item.ItemDisplayContext transformType,
                PoseStack poseStack,
                boolean applyLeftHandTransform
        ) {
            BakedModel result = super.applyTransform(
                    transformType,
                    poseStack,
                    applyLeftHandTransform
            );

            float scale = 1.0F / 16.0F;

            switch (transformType) {
                case FIXED:
                    poseStack.translate(
                            scale * 0.5F,
                            scale - (size / 0.75F) * scale,
                            scale * 1.25F
                    );
                    break;

                case THIRD_PERSON_RIGHT_HAND:
                case THIRD_PERSON_LEFT_HAND:
                    poseStack.translate(
                            0.0F,
                            scale - size * scale,
                            0.0F
                    );
                    break;

                default:
                    break;
            }

            return result;
        }
    }
}
