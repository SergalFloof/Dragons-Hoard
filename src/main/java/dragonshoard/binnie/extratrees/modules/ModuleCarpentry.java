package dragonshoard.binnie.extratrees.modules;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.binnie.core.modules.BlankModule;
import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.api.CarpentryManager;
import dragonshoard.binnie.extratrees.blocks.BlockCarpentry;
import dragonshoard.binnie.extratrees.blocks.BlockCarpentryPanel;
import dragonshoard.binnie.extratrees.blocks.BlockStainedDesign;
import dragonshoard.binnie.extratrees.carpentry.CarpentryInterface;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;
import dragonshoard.forestry.design.DesignHelper;
import dragonshoard.forestry.design.api.IDesignSystem;
import dragonshoard.forestry.design.blocks.DesignBlock;
import dragonshoard.forestry.design.items.ItemDesign;
import net.minecraftforge.common.MinecraftForge;

@ForestryModule(moduleID = ExtraTreesModuleUIDs.CARPENTRY, containerID = Constants.EXTRA_TREES_MOD_ID, name = "Carpentry", unlocalizedDescription = "extratrees.module.carpentry")
public class ModuleCarpentry extends BlankModule {

	static {
		CarpentryManager.carpentryInterface = new CarpentryInterface();
	}

	public static BlockCarpentry blockCarpentry;
	public static BlockCarpentry blockPanel;
	public static BlockStainedDesign blockStained;

	public ModuleCarpentry() {
		super(Constants.EXTRA_TREES_MOD_ID, ExtraTreesModuleUIDs.MACHINES);
	}

	public static DesignBlock getCarpentryPanel(final IDesignSystem system, final int meta) {
		final DesignBlock block = DesignHelper.getDesignBlock(system, meta);
		block.setPanel();
		return block;
	}

	@Override
	public void registerItemsAndBlocks() {
		blockCarpentry = new BlockCarpentry("carpentry");
		blockPanel = new BlockCarpentryPanel();
		blockStained = new BlockStainedDesign();
		ExtraTrees.proxy.registerBlock(blockCarpentry, new ItemDesign(blockCarpentry));
		ExtraTrees.proxy.registerBlock(blockPanel, new ItemDesign(blockPanel));
		ExtraTrees.proxy.registerBlock(blockStained, new ItemDesign(blockStained));

		MinecraftForge.EVENT_BUS.register(blockCarpentry);
	}
}
