package dragonshoard.binnie.core.integration.extrabees;

import dragonshoard.forestry.core.modules.IModuleLifecycle;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.fml.ModList;

import javax.annotation.Nullable;

public class ExtraBeesIntegration implements IModuleLifecycle {

    private static final boolean loaded;

    @Nullable
    private static IAlleleBeeSpecies water;

    @Nullable
    private static IAlleleBeeSpecies rock;

    @Nullable
    private static IAlleleBeeSpecies basalt;

    @Nullable
    private static IAlleleBeeSpecies marble;

    @Nullable
    private static Block hive;

    static {
        loaded = ModList.get().isLoaded("extrabees");
    }

    public static boolean isLoaded() {
        return loaded;
    }

    @Override
    public void preInit() {
    }

    @Override
    public void init() {
        if (!loaded) {
            return;
        }

        ResourceLocation hiveId = new ResourceLocation("extrabees", "hive");

        Block registeredHive = BuiltInRegistries.BLOCK.get(hiveId);

        if (registeredHive != BuiltInRegistries.BLOCK.get(
                new ResourceLocation("minecraft", "air"))) {
            hive = registeredHive;
        }
    }

    @Override
    public void postInit() {
        if (!loaded) {
            return;
        }

        water = getExtraBeesSpecies("water");
        rock = getExtraBeesSpecies("rock");
        basalt = getExtraBeesSpecies("basalt");
        marble = getExtraBeesSpecies("marble");
    }

    public static ItemStack getHive(@Nullable IAlleleSpecies speciesCurrent) {
        if (speciesCurrent == null || hive == null) {
            return ItemStack.EMPTY;
        }

        if (speciesCurrent == water) {
            return new ItemStack(hive, 1);
        }

        if (speciesCurrent == rock) {
            return new ItemStack(hive, 1);
        }

        if (speciesCurrent == basalt) {
            return new ItemStack(hive, 1);
        }

        if (speciesCurrent == marble) {
            return new ItemStack(hive, 1);
        }

        return ItemStack.EMPTY;
    }

    @Nullable
    private IAlleleBeeSpecies getExtraBeesSpecies(String species) {
        return (IAlleleBeeSpecies) AlleleManager.alleleRegistry.getAllele(
            "extrabees.species." + species
        );
    }
}