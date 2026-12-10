package dragonshoard.forestry.core.models;

import java.util.List;
import java.util.Map;
import java.util.Collections;

import javax.annotation.Nullable;

import dragonshoard.forestry.api.botany.gardening.EnumAcidity;
import dragonshoard.forestry.api.botany.gardening.EnumMoisture;
import dragonshoard.forestry.botany.blocks.BlockPlant;
import dragonshoard.forestry.botany.blocks.BlockSoil;
import dragonshoard.forestry.botany.blocks.PlantType;
import dragonshoard.forestry.botany.items.ItemSoil;
import dragonshoard.forestry.botany.items.ItemWeed;
import dragonshoard.forestry.core.config.Constants;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class BotanyItemModel implements BakedModel {

    private final BakedModel baseModel;
    private final Map<ModelResourceLocation, BakedModel> models;

    private final ItemOverrides overrides = new ItemOverrides() {
        @Override
        public BakedModel resolve(
                BakedModel original,
                ItemStack stack,
                @Nullable ClientLevel level,
                @Nullable LivingEntity entity,
                int seed
        ) {
            String modelPath = getModelPath(stack);

            if (modelPath == null) {
                return baseModel;
            }

            ModelResourceLocation location =
                    new ModelResourceLocation(
                            new ResourceLocation(Constants.ASSETS, modelPath),
                            "inventory"
                    );

            return models.getOrDefault(location, baseModel);
        }
    };

    public BotanyItemModel(
            BakedModel baseModel,
            Map<ModelResourceLocation, BakedModel> models
    ) {
        this.baseModel = baseModel;
        this.models = models;
    }

    @Nullable
    private static String getModelPath(ItemStack stack) {
        if (stack.getItem() instanceof ItemSoil soilItem
                && soilItem.getBlock() instanceof BlockSoil soil) {

            EnumAcidity acidity = BlockSoil.getStackAcidity(stack);
            EnumMoisture moisture = BlockSoil.getStackMoisture(stack);

            String variant = "";

            if (acidity != EnumAcidity.NEUTRAL) {
                variant = acidity.getSerializedName();
            }

            if (moisture != EnumMoisture.NORMAL) {
                if (!variant.isEmpty()) {
                    variant += "_";
                }

                variant += moisture.getSerializedName();
            }

            if (variant.isEmpty()) {
                variant = "normal";
            }

            String folder = soil.getType().getSerializedName();

            if (soil.isWeedKilled()) {
                folder += "_no_weed";
            }

            return "item/" + folder + "/" + variant;
        }

        if (stack.getItem() instanceof ItemWeed) {
            PlantType type =
                    PlantType.getType(stack.getDamageValue());

            return "item/" + type.getSerializedName();
        }

        return null;
    }

    @Override
    public List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            RandomSource random
    ) {
        return baseModel.getQuads(state, side, random);
    }

    @Override
    public boolean useAmbientOcclusion() {
        return baseModel.useAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return baseModel.isGui3d();
    }

    @Override
    public boolean usesBlockLight() {
        return baseModel.usesBlockLight();
    }

    @Override
    public boolean isCustomRenderer() {
        return baseModel.isCustomRenderer();
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return baseModel.getParticleIcon();
    }

    @Override
    public ItemTransforms getTransforms() {
        return baseModel.getTransforms();
    }

    @Override
    public ItemOverrides getOverrides() {
        return overrides;
    }
}