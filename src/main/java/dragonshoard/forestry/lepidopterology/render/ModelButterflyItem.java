 
package dragonshoard.forestry.lepidopterology.render;

import java.util.concurrent.TimeUnit;

import javax.annotation.Nullable;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mojang.logging.LogUtils;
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

import dragonshoard.forestry.api.genetics.IAlleleFloat;
import dragonshoard.forestry.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.forestry.api.lepidopterology.IAlleleButterflySpecies;
import dragonshoard.forestry.core.genetics.Genome;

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

            return new ButterflyBakedModel(
                    baseModel,
                    new ButterflyItemOverrides(
                            this,
                            baker,
                            spriteGetter,
                            modelState,
                            modelLocation
                    )
            );
        }

        /**
         * Resolve the texture from the files that are actually present.
         *
         * The species definitions use the modern "lepi_" naming convention,
         * but several shipped Forestry textures retain their older filenames.
         * Prefer the requested name, then retry without the "lepi_" prefix.
         */
        private ResourceLocation resolveSpeciesTexture(
                IAlleleButterflySpecies species
        ) {
            ResourceLocation requested =
                    new ResourceLocation(species.getItemTexture());

            net.minecraft.server.packs.resources.ResourceManager resources =
                    Minecraft.getInstance().getResourceManager();

            String path = requested.getPath();
            String prefix = "item/butterflies/lepi_";

            // Prefer the original texture filename without the migration
            // prefix. Several shipped Forestry textures use this naming.
            if (path.startsWith(prefix)) {
                ResourceLocation originalName = new ResourceLocation(
                        requested.getNamespace(),
                        "item/butterflies/" + path.substring(prefix.length())
                );

                if (textureFileExists(resources, originalName)) {
                    return originalName;
                }
            }

            // Some species genuinely use a lepi_-prefixed texture.
            if (textureFileExists(resources, requested)) {
                return requested;
            }

            // Preserve the requested location so Minecraft's missing-texture
            // handling remains visible if neither candidate exists.
            return requested;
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

        private BakedModel bakeForSpecies(
                ModelBaker baker,
                java.util.function.Function<Material, TextureAtlasSprite> spriteGetter,
                ModelState modelState,
                ResourceLocation modelLocation,
                IAlleleButterflySpecies species,
                float size
        ) {
            ResourceLocation texture =
                    resolveSpeciesTexture(species);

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

            /*
             * Species models are baked after the initial ModelBakery pass.
             * The original spriteGetter is tied to that pass and is not a
             * reliable long-lived lookup for dynamically selected textures.
             * Resolve the already-stitched sprite from the live block atlas.
             */
            java.util.function.Function<ResourceLocation, TextureAtlasSprite> atlas =
                    Minecraft.getInstance().getTextureAtlas(
                            net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS
                    );
            TextureAtlasSprite speciesSprite = atlas.apply(texture);

            java.util.function.Function<Material, TextureAtlasSprite> speciesSpriteGetter =
                    material -> speciesSprite;

            BakedModel bakedModel = model.bake(
                    baker,
                    model,
                    speciesSpriteGetter,
                    modelState,
                    modelLocation,
                    true
            );

            float scale = 1.0F / 16.0F;

            return new SizedButterflyBakedModel(
                    new dragonshoard.forestry.core.models.TRSRBakedModel(
                            bakedModel,
                            -0.03125F,
                            0.25F - size * 0.37F,
                            -0.03125F + size * scale,
                            size * 1.4F
                    ),
                    size
            );
        }
    }

    /**
     * Resolves the butterfly genome and selects its species-specific model.
     */
    private static final class ButterflyItemOverrides extends ItemOverrides {

        private final ButterflyGeometry geometry;
        private final ModelBaker baker;
        private final java.util.function.Function<Material, TextureAtlasSprite> spriteGetter;
        private final ModelState modelState;
        private final ResourceLocation modelLocation;

        private ButterflyItemOverrides(
                ButterflyGeometry geometry,
                ModelBaker baker,
                java.util.function.Function<Material, TextureAtlasSprite> spriteGetter,
                ModelState modelState,
                ResourceLocation modelLocation
        ) {
            this.geometry = geometry;
            this.baker = baker;
            this.spriteGetter = spriteGetter;
            this.modelState = modelState;
            this.modelLocation = modelLocation;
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

            BakedModel bakedModel = CACHE.getIfPresent(key);

            if (bakedModel == null) {
                bakedModel = geometry.bakeForSpecies(
                        baker,
                        spriteGetter,
                        modelState,
                        modelLocation,
                        species,
                        sizeValue
                );

                CACHE.put(key, bakedModel);
            }

            return bakedModel;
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
