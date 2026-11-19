package dragonshoard.binnie.botany.modules;

import dragonshoard.binnie.botany.Botany;
import dragonshoard.binnie.botany.machines.BotanyMachine;
import dragonshoard.binnie.core.Constants;
import dragonshoard.binnie.core.Mods;
import dragonshoard.binnie.core.machines.MachineGroup;
import dragonshoard.binnie.core.modules.BlankModule;
import dragonshoard.binnie.core.modules.BotanyModuleUIDs;
import dragonshoard.binnie.core.util.RecipeUtil;
import dragonshoard.forestry.api.core.Tabs;
import dragonshoard.forestry.api.modules.ForestryModule;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

@ForestryModule(moduleID = BotanyModuleUIDs.MACHINES, containerID = Constants.BOTANY_MOD_ID, name = "Machines", unlocalizedDescription = "botany.module.machines")
public class ModuleMachine extends BlankModule {
	public static Block blockMachine;

	public ModuleMachine() {
		super(Constants.BOTANY_MOD_ID, BotanyModuleUIDs.CORE);
	}

	@Override
	public void registerItemsAndBlocks() {
		final MachineGroup machineGroup = new MachineGroup(Botany.instance, "machine", "machine", BotanyMachine.values());
		machineGroup.setCreativeTab(Tabs.tabArboriculture);
		blockMachine = machineGroup.getBlock();
	}

	@Override
	public void doInit() {
		RecipeUtil recipeUtil = new RecipeUtil(Constants.BOTANY_MOD_ID);
		ItemStack tileworkerBase;
		Item provenGear = ForgeRegistries.ITEMS.getValue(new ResourceLocation(Constants.EXTRA_TREES_MOD_ID, "proven_gear"));
		if (provenGear != null) {
			tileworkerBase = new ItemStack(provenGear);
		} else {
			tileworkerBase = Mods.dragonshoard.forestry.stack("oak_stick");
		}
		recipeUtil.addRecipe("tileworker", BotanyMachine.Tileworker.get(1),
			"wGw", "GsG", "ggg",
			'G', Blocks.GLASS,
			'g', tileworkerBase,
			'w', Items.CLAY_BALL,
			's', Mods.dragonshoard.forestry.stack("impregnated_casing")
		);
	}
}
