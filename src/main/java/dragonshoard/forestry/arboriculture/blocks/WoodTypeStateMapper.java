
package dragonshoard.forestry.arboriculture.blocks;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import dragonshoard.forestry.api.arboriculture.EnumVanillaWoodType;
import dragonshoard.forestry.api.arboriculture.IWoodStateMapper;
import dragonshoard.forestry.api.arboriculture.IWoodType;
import dragonshoard.forestry.arboriculture.IWoodTyped;
import dragonshoard.forestry.core.config.Constants;

public class WoodTypeStateMapper implements IWoodStateMapper {

    private final IWoodTyped woodTyped;
    private final String blockPath;

    @Nullable
    private final PropertyWoodType<?> propertyWoodType;

    private final List<Property<?>> propertiesToRemove = new ArrayList<>();

    public WoodTypeStateMapper(
            IWoodTyped woodTyped,
            @Nullable PropertyWoodType<?> propertyWoodType) {

        this.woodTyped = woodTyped;
        this.blockPath = woodTyped.getBlockKind().toString();
        this.propertyWoodType = propertyWoodType;
    }

    public WoodTypeStateMapper(
            IWoodTyped woodTyped,
            String blockPath,
            @Nullable PropertyWoodType<?> propertyWoodType) {

        this.woodTyped = woodTyped;
        this.blockPath = blockPath;
        this.propertyWoodType = propertyWoodType;
    }

    public WoodTypeStateMapper addPropertyToRemove(Property<?> property) {
        propertiesToRemove.add(property);
        return this;
    }

    @Override
    public ModelResourceLocation getModelLocation(BlockState state) {
        Map<Property<?>, Comparable<?>> properties =
                getModelProperties(state);

        IWoodType woodType = getWoodType(state);
        Block block = state.getBlock();
        ResourceLocation registryName = BuiltInRegistries.BLOCK.getKey(block);

        // Individually registered logs use the model IDs declared by their
        // blockstate JSON. Forestry logs use their registered Forestry model;
        // vanilla fireproof logs reuse the corresponding vanilla log model.
        if (woodTyped instanceof BlockForestryLog<?> forestryLog
                && forestryLog.hasFixedWoodType()) {
            ResourceLocation modelLocation;

            if (woodType instanceof EnumVanillaWoodType) {
                modelLocation = new ResourceLocation(
                        "minecraft",
                        "block/" + woodType.getSerializedName() + "_log"
                );
            } else if (woodType instanceof dragonshoard.forestry.api.arboriculture.EnumForestryWoodType forestryWood
                    && forestryWood.usesAdditionalWoodTextures()) {
                // Additional Forestry species use the legacy per-wood model
                // IDs referenced by their blockstate JSON, for example
                // forestry:block/arboriculture/log/apple.
                modelLocation = new ResourceLocation(
                        registryName.getNamespace(),
                        "block/arboriculture/log/" + woodType.getSerializedName()
                );
            } else {
                // Original Forestry logs, including their fireproof
                // counterparts, share the model ID named by the blockstate.
                // For example, both larch_log and larch_fireproof_log use
                // forestry:block/larch_log.
                modelLocation = new ResourceLocation(
                        registryName.getNamespace(),
                        "block/" + woodType.getSerializedName() + "_log"
                );
            }

            return new ModelResourceLocation(
                    modelLocation,
                    getPropertyString(properties)
            );
        }

        if (woodType instanceof EnumVanillaWoodType) {
            return getVanillaModelResourceLocation(
                    block,
                    woodType,
                    properties
            );
        }

        return getModelResourceLocation(
                woodType,
                properties,
                registryName.getNamespace()
        );
    }

    @Override
    public ModelResourceLocation getDefaultModelResourceLocation(
            BlockState state) {

        Map<Property<?>, Comparable<?>> properties =
                getModelProperties(state);

        ResourceLocation location = new ResourceLocation(
                Constants.MOD_ID,
                "block/arboriculture/" + blockPath
        );

        return new ModelResourceLocation(
                location,
                getPropertyString(properties)
        );
    }

    private IWoodType getWoodType(BlockState state) {
        if (propertyWoodType != null) {
            return (IWoodType) state.getValue(propertyWoodType);
        }

        return woodTyped.getWoodType(0);
    }

    private Map<Property<?>, Comparable<?>> getModelProperties(
            BlockState state) {

        Map<Property<?>, Comparable<?>> properties =
                new java.util.LinkedHashMap<>();

        for (Map.Entry<Property<?>, Comparable<?>> entry
                : state.getValues().entrySet()) {

            Property<?> property = entry.getKey();

            if (property == propertyWoodType
                    || propertiesToRemove.contains(property)) {
                continue;
            }

            properties.put(property, entry.getValue());
        }

        return properties;
    }

    private ModelResourceLocation getModelResourceLocation(
            IWoodType woodType,
            Map<Property<?>, Comparable<?>> properties,
            String modId) {

        ResourceLocation location = new ResourceLocation(
                modId,
                "arboriculture/" + blockPath + "/"
                        + woodType.getSerializedName()
        );

        return new ModelResourceLocation(
                location,
                getPropertyString(properties)
        );
    }

    private ModelResourceLocation getVanillaModelResourceLocation(
            Block block,
            IWoodType woodType,
            Map<Property<?>, Comparable<?>> properties) {

        String resourceLocation;

        if (woodType == EnumVanillaWoodType.OAK
                && (block instanceof FenceGateBlock
                || block instanceof FenceBlock)) {

            resourceLocation = blockPath;
        } else {
            resourceLocation =
                    woodType.getSerializedName() + "_" + blockPath;
        }

        return new ModelResourceLocation(
                new ResourceLocation("minecraft", resourceLocation),
                getPropertyString(properties)
        );
    }

    private String getPropertyString(
            Map<Property<?>, Comparable<?>> properties) {

        if (properties.isEmpty()) {
            return "normal";
        }

        List<Map.Entry<Property<?>, Comparable<?>>> entries =
                new ArrayList<>(properties.entrySet());

        entries.sort(Comparator.comparing(
                entry -> entry.getKey().getName()
        ));

        StringBuilder result = new StringBuilder();

        for (Map.Entry<Property<?>, Comparable<?>> entry : entries) {
            if (result.length() > 0) {
                result.append(",");
            }

            result.append(entry.getKey().getName())
                    .append("=")
                    .append(getPropertyValueName(
                            entry.getKey(),
                            entry.getValue()
                    ));
        }

        return result.toString();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private String getPropertyValueName(
            Property property,
            Comparable value) {

        return property.getName(value);
    }
}
