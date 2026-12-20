package dragonshoard.arboretum.genetics.machine.acclimatiser;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.EnumBeeChromosome;
import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.EnumTolerance;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.genetics.acclimatiser.IToleranceType;
import dragonshoard.arboretum.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.Tolerance;
import dragonshoard.arboretum.core.items.EnumContainerType;
import dragonshoard.arboretum.core.utils.LegacyOreTagUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Acclimatiser {

    public static final int[] SLOT_RESERVE = new int[]{0, 1, 2, 3};
    public static final int SLOT_TARGET = 4;
    public static final int[] SLOT_ACCLIMATISER = new int[]{5, 6, 7};
    public static final int[] SLOT_DRONE = new int[]{8, 9, 10, 11};

    private static final List<ToleranceSystem> toleranceSystems = new ArrayList<>();
    private static final List<IToleranceType> toleranceTypes = new ArrayList<>();

    private static final Map<ItemStack, Float> temperatureItems = new HashMap<>();
    private static final Map<ItemStack, Float> humidityItems = new HashMap<>();

    private static final Map<TagKey<Item>, Float> temperatureTags = new HashMap<>();
    private static final Map<TagKey<Item>, Float> humidityTags = new HashMap<>();

    @Nullable
    private static ToleranceSystem getToleranceSystem(
            final ItemStack stack,
            final ItemStack acclim
    ) {
        final ISpeciesRoot root =
                AlleleManager.alleleRegistry.getSpeciesRoot(stack);

        if (root != null) {
            for (final ToleranceSystem system : toleranceSystems) {
                if (Objects.equals(
                        root.getUID(),
                        system.getSpeciesRootUid()
                ) && system.getType().hasEffect(acclim)) {
                    return system;
                }
            }
        }

        return null;
    }

    public static void addTolerance(
            final IChromosomeType chromosome,
            final IToleranceType type
    ) {
        Objects.requireNonNull(chromosome, "chromosome must not be null");
        Objects.requireNonNull(type, "type must not be null");

        toleranceSystems.add(new ToleranceSystem(chromosome, type));
        toleranceTypes.add(type);
    }

    public static List<IToleranceType> getToleranceTypes() {
        return toleranceTypes;
    }

    public static float getTemperatureEffect(final ItemStack item) {
        for (Map.Entry<TagKey<Item>, Float> entry : temperatureTags.entrySet()) {
            if (item.is(entry.getKey())) {
                return entry.getValue();
            }
        }

        for (Map.Entry<ItemStack, Float> entry : temperatureItems.entrySet()) {
            if (matchesItem(entry.getKey(), item)) {
                return entry.getValue();
            }
        }

        return 0.0f;
    }

    public static float getHumidityEffect(final ItemStack item) {
        for (Map.Entry<TagKey<Item>, Float> entry : humidityTags.entrySet()) {
            if (item.is(entry.getKey())) {
                return entry.getValue();
            }
        }

        for (Map.Entry<ItemStack, Float> entry : humidityItems.entrySet()) {
            if (matchesItem(entry.getKey(), item)) {
                return entry.getValue();
            }
        }

        return 0.0f;
    }

    private static boolean matchesItem(
            final ItemStack registered,
            final ItemStack candidate
    ) {
        if (registered.isEmpty() || candidate.isEmpty()) {
            return false;
        }

        return registered.getItem() == candidate.getItem()
                && Objects.equals(registered.getTag(), candidate.getTag());
    }

    public static void addTemperatureItem(
            final ItemStack itemStack,
            final float amount
    ) {
        if (itemStack.isEmpty()) {
            return;
        }

        temperatureItems.put(itemStack.copy(), amount);
    }

    public static void addHumidityItem(
            final ItemStack itemStack,
            final float amount
    ) {
        if (itemStack.isEmpty()) {
            return;
        }

        humidityItems.put(itemStack.copy(), amount);
    }

    public static void addTemperatureDict(
            final String oreDict,
            final float amount
    ) {
        if (oreDict == null || oreDict.isEmpty()) {
            return;
        }

        final ResourceLocation tagLocation =
        		LegacyOreTagUtil.getLegacyOreTag(oreDict);

        if (tagLocation != null) {
            temperatureTags.put(
                    TagKey.create(Registries.ITEM, tagLocation),
                    amount
            );
        }
    }

    public static void addHumidityDict(
            final String oreDict,
            final float amount
    ) {
        if (oreDict == null || oreDict.isEmpty()) {
            return;
        }

        final ResourceLocation tagLocation =
        		LegacyOreTagUtil.getLegacyOreTag(oreDict);

        if (tagLocation != null) {
            humidityTags.put(
                    TagKey.create(Registries.ITEM, tagLocation),
                    amount
            );
        }
    }

    public static void setupRecipes() {
    	if (ForestryAPI.moduleManager != null
    	        && ForestryAPI.moduleManager.isModuleEnabled(
    	        		Constants.ASSETS,
    	                "apiculture"
    	        )) {
            addTolerance(
                    EnumBeeChromosome.HUMIDITY_TOLERANCE,
                    ToleranceType.Humidity
            );

            addTolerance(
                    EnumBeeChromosome.TEMPERATURE_TOLERANCE,
                    ToleranceType.Temperature
            );
        }

    	if (ForestryAPI.moduleManager != null
    	        && ForestryAPI.moduleManager.isModuleEnabled(
    	        		Constants.ASSETS,
    	                "lepidopterology"
    	        )) {
            addTolerance(
                    EnumButterflyChromosome.HUMIDITY_TOLERANCE,
                    ToleranceType.Humidity
            );

            addTolerance(
                    EnumButterflyChromosome.TEMPERATURE_TOLERANCE,
                    ToleranceType.Temperature
            );
        }

        addTemperatureItem(new ItemStack(Items.BLAZE_POWDER), 0.5f);
        addTemperatureItem(new ItemStack(Items.BLAZE_ROD), 0.75f);
        addTemperatureItem(new ItemStack(Items.LAVA_BUCKET), 0.75f);
        addTemperatureItem(new ItemStack(Items.SNOWBALL), -0.15f);
        addTemperatureItem(new ItemStack(Blocks.ICE), -0.75f);

        addHumidityItem(new ItemStack(Items.WATER_BUCKET), 0.75f);

        addHumidityDict("sand", -0.15f);

        addTemperatureItem(
                EnumContainerType.CAN.getFilled(Fluids.LAVA),
                0.75f
        );

        addTemperatureItem(
                EnumContainerType.REFRACTORY.getFilled(Fluids.LAVA),
                0.75f
        );

        addHumidityItem(
                EnumContainerType.CAN.getFilled(Fluids.WATER),
                0.75f
        );

        addHumidityItem(
                EnumContainerType.REFRACTORY.getFilled(Fluids.WATER),
                0.75f
        );

        addHumidityItem(
                EnumContainerType.CAPSULE.getFilled(Fluids.WATER),
                0.75f
        );
    }

    public static boolean canAcclimatise(
            final ItemStack stack,
            final List<ItemStack> acclimatisers
    ) {
        if (stack.isEmpty() || acclimatisers.isEmpty()) {
            return true;
        }

        for (final ItemStack acclim : acclimatisers) {
            if (canAcclimatise(stack, acclim)) {
                return true;
            }
        }

        return false;
    }

    public static boolean canAcclimatise(
            final ItemStack stack,
            final ItemStack acclim
    ) {
        final ToleranceSystem system =
                getToleranceSystem(stack, acclim);

        return system != null && system.canAlter(stack, acclim);
    }

    public static ItemStack acclimatise(
            final ItemStack stack,
            final ItemStack acc
    ) {
        final ToleranceSystem system =
                getToleranceSystem(stack, acc);

        if (system == null) {
            return stack;
        }

        return system.alter(stack, acc);
    }

    public static Tolerance alterTolerance(
            final Tolerance tolerance,
            final float effect
    ) {
        final int[] bounds = tolerance.getBounds();

        final int[] range;

        if (effect < 0.0f) {
            range = new int[]{bounds[0] - 1, bounds[1]};
        } else {
            range = new int[]{bounds[0], bounds[1] + 1};
        }

        if (range[0] < -5) {
            range[0] = -5;
        }

        if (range[1] > 5) {
            range[1] = 5;
        }

        final EnumTolerance[] up = {
                EnumTolerance.NONE,
                EnumTolerance.UP_1,
                EnumTolerance.UP_2,
                EnumTolerance.UP_3,
                EnumTolerance.UP_4,
                EnumTolerance.UP_5
        };

        final EnumTolerance[] down = {
                EnumTolerance.NONE,
                EnumTolerance.DOWN_1,
                EnumTolerance.DOWN_2,
                EnumTolerance.DOWN_3,
                EnumTolerance.DOWN_4,
                EnumTolerance.DOWN_5
        };

        final EnumTolerance[] both = {
                EnumTolerance.NONE,
                EnumTolerance.BOTH_1,
                EnumTolerance.BOTH_2,
                EnumTolerance.BOTH_3,
                EnumTolerance.BOTH_4,
                EnumTolerance.BOTH_5
        };

        if (range[0] == 0) {
            return Tolerance.get(up[range[1]]);
        }

        if (range[1] == 0) {
            return Tolerance.get(down[-range[0]]);
        }

        final int average =
                (int) ((-range[0] + range[1]) / 2.0f + 0.6f);

        return Tolerance.get(both[average]);
    }
}
