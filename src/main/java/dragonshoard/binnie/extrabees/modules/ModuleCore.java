
package dragonshoard.binnie.extrabees.modules;

import javax.annotation.Nullable;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.genetics.AlleleSpeciesRegisterEvent;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.modules.IForestryModule;

import dragonshoard.binnie.extrabees.genetics.ExtraBeeDefinition;
import dragonshoard.binnie.extrabees.genetics.ExtraBeesFlowers;
import dragonshoard.binnie.extrabees.genetics.effect.ExtraBeesEffect;
import dragonshoard.binnie.extrabees.init.BlockRegister;
import dragonshoard.binnie.extrabees.init.ItemRegister;
import dragonshoard.binnie.extrabees.init.RecipeRegister;
import dragonshoard.binnie.extrabees.items.ItemHoneyCrystal;
import dragonshoard.binnie.extrabees.items.ItemMiscProduct;
import dragonshoard.binnie.extrabees.items.types.EnumHoneyComb;
import dragonshoard.binnie.extrabees.utils.AlvearyMutationHandler;
import dragonshoard.binnie.extrabees.worldgen.ExtraBeesWorldGenerator;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

@ForestryModule(
    moduleID = ExtraBeesModuleUIDs.CORE,
    containerID = Constants.EXTRA_BEES_MOD_ID,
    name = "Core",
    unlocalizedDescription = "extrabees.module.core",
    coreModule = true
)
public class ModuleCore implements IForestryModule {

    @Nullable
    public static Block hive;

    @Nullable
    public static Block ectoplasm;

    @Nullable
    public static Item comb;

    @Nullable
    public static Item propolis;

    @Nullable
    public static Item honeyDrop;

    @Nullable
    public static ItemHoneyCrystal honeyCrystal;

    @Nullable
    public static ItemMiscProduct itemMisc;

    @Nullable
    public static Item dictionaryBees;

    @Override
    public void setupAPI() {
    }

    @Override
    public void disabledSetupAPI() {
    }

    @Override
    public void registerItemsAndBlocks() {
        BlockRegister.preInitBlocks();
        ItemRegister.preInitItems();
    }

    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void doInit() {
        EnumHoneyComb.addSubtypes();
        ExtraBeesEffect.doInit();
        ExtraBeesFlowers.doInit();
        ExtraBeeDefinition.doInit();

        BlockRegister.doInitBlocks();

        ExtraBeesWorldGenerator extraBeesWorldGenerator =
                new ExtraBeesWorldGenerator();
        extraBeesWorldGenerator.doInit();

        AlvearyMutationHandler.registerMutationItems();
    }

    @Override
    public void registerRecipes() {
        RecipeRegister.doInitRecipes();
    }

    @SubscribeEvent
    public static void onRegisterSpecies(
            AlleleSpeciesRegisterEvent<IAlleleBeeSpecies> event) {

        if (event.getRoot() != BeeManager.beeRoot) {
            return;
        }

        ExtraBeeDefinition.doPreInit();
    }

    @SubscribeEvent
    public void onMissingItem(MissingMappingsEvent event) {
        for (MissingMappingsEvent.Mapping<Item> entry :
                event.getAllMappings(ForgeRegistries.Keys.ITEMS)) {

            if (entry.getKey().equals(
                    new ResourceLocation("genetics", "dictionary"))) {

                Item value = ForgeRegistries.ITEMS.getValue(
                        new ResourceLocation("extrabees", "dictionary"));

                if (value != null) {
                    entry.remap(value);
                }
            }
        }
    }
}
