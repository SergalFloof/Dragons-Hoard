package dragonshoard.binnie.extrabees.modules;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.binnie.core.modules.BlankModule;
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
import dragonshoard.binnie.extrabees.utils.MaterialBeehive;
import dragonshoard.binnie.extrabees.worldgen.ExtraBeesWorldGenerator;
import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.genetics.AlleleSpeciesRegisterEvent;
import dragonshoard.forestry.api.modules.ForestryModule;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import javax.annotation.Nullable;

@ForestryModule(moduleID = ExtraBeesModuleUIDs.CORE, containerID = Constants.EXTRA_BEES_MOD_ID, name = "Core", unlocalizedDescription = "extrabees.module.core", coreModule = true)
public class ModuleCore extends BlankModule {

	@Nullable
	public static Material materialBeehive;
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

	public ModuleCore() {
		super("forestry", "apiculture");
	}

	@Override
	public void setupAPI() {

	}

	@Override
	public void disabledSetupAPI() {

	}

	@Override
	public void registerItemsAndBlocks() {
		materialBeehive = new MaterialBeehive();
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
		ExtraBeesWorldGenerator extraBeesWorldGenerator = new ExtraBeesWorldGenerator();
		extraBeesWorldGenerator.doInit();
		AlvearyMutationHandler.registerMutationItems();
	}

	@Override
	public void registerRecipes() {
		RecipeRegister.doInitRecipes();
	}

	@SubscribeEvent
	public static void onRegisterSpecies(AlleleSpeciesRegisterEvent<IAlleleBeeSpecies> event) {
		if (event.getRoot() != BeeManager.beeRoot) {
			return;
		}
		ExtraBeeDefinition.doPreInit();
	}

	@SubscribeEvent
	public void onMissingItem(RegistryEvent.MissingMappings<Item> event) {
		for (RegistryEvent.MissingMappings.Mapping<Item> entry : event.getAllMappings()) {
			if (entry.key.toString().equals("genetics:dictionary")) {
				ResourceLocation newTotem = new ResourceLocation("extrabees:dictionary");
				Item value = event.getRegistry().getValue(newTotem);
				if (value != null) {
					entry.remap(value);
				}
			}
		}
	}
}
