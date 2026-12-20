package dragonshoard.arboretum.core.models;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import dragonshoard.arboretum.api.botany.gardening.EnumAcidity;
import dragonshoard.arboretum.api.botany.gardening.EnumMoisture;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerStage;
import dragonshoard.arboretum.api.botany.genetics.IFlower;
import dragonshoard.arboretum.botany.blocks.BlockSoil;
import dragonshoard.arboretum.botany.blocks.PlantType;
import dragonshoard.arboretum.botany.core.BotanyCore;
import dragonshoard.arboretum.botany.items.ItemFlowerGE;
import dragonshoard.arboretum.botany.items.ItemSoil;
import dragonshoard.arboretum.botany.items.ItemWeed;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.debug.BotanyModelDebug;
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
    private final Map<ResourceLocation, BakedModel> models;
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final Set<String> LOGGED_LOOKUPS =
            ConcurrentHashMap.newKeySet();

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

    	    ResourceLocation location =
    	            new ResourceLocation(Constants.ASSETS, modelPath);

    	    BakedModel foundModel = models.get(location);


String itemName =
        net.minecraft.core.registries.BuiltInRegistries.ITEM
                .getKey(stack.getItem()).toString();

String logKey = itemName + " -> " + location;

if (LOGGED_LOOKUPS.add(logKey)) {
    BotanyModelDebug.log(
            "Item: " + itemName
            + " | Requested model: " + location
            + " | Found: " + (foundModel != null)
            + " | Result: "
            + (foundModel != null
                    ? "USING VARIANT"
                    : "USING BASE MODEL")
    );
}


    	    return foundModel != null ? foundModel : baseModel;
    	}
    };

    public BotanyItemModel(
            BakedModel baseModel,
            Map<ResourceLocation, BakedModel> models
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

            String folder = soil.getSoilType().getSerializedName();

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
        
        if (stack.getItem() instanceof ItemFlowerGE flowerItem) {
            EnumFlowerStage stage = flowerItem.getFlowerStage();

            if (stage == EnumFlowerStage.SEED) {
                return "item/flowers/seed";
            }

            if (stage == EnumFlowerStage.POLLEN) {
                return "item/flowers/pollen";
            }

            IFlower flower = BotanyCore.getFlowerRoot().getMember(stack);

            if (flower == null) {
                return "item/flowers/dandelion";
            }

            var flowerType = flower.getGenome().getPrimary().getType();

            String folder = flowerType.getSections() > 1
                    ? "double/"
                    : "";

            return "item/flowers/" + folder + flowerType.getName();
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