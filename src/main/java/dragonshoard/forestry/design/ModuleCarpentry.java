
package dragonshoard.forestry.design;

import dragonshoard.forestry.api.arboriculture.CarpentryManager;
import dragonshoard.forestry.api.design.IDesignSystem;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;
import dragonshoard.forestry.design.blocks.BlockCarpentry;
import dragonshoard.forestry.design.blocks.BlockStainedDesign;
import dragonshoard.forestry.design.blocks.DesignBlock;
import dragonshoard.forestry.design.carpentry.CarpentryInterface;
import dragonshoard.forestry.design.carpentry.CarpentryWoodMaterial;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.registration.BlockRegistration;

import net.minecraftforge.common.MinecraftForge;

@ForestryModule(
        moduleID = ExtraTreesModuleUIDs.CARPENTRY,
        containerID = Constants.EXTRA_TREES_MOD_ID,
        name = "Carpentry",
        unlocalizedDescription = "extratrees.module.carpentry"
)
public class ModuleCarpentry extends BlankForestryModule {

    static {
        CarpentryManager.carpentryInterface = new CarpentryInterface();
    }

    public static BlockCarpentry blockCarpentry;
    public static BlockCarpentry blockPanel;
    public static BlockStainedDesign blockStained;

    public ModuleCarpentry() {
        // BlankForestryModule uses its implicit no-argument constructor.
    }

    public static DesignBlock getCarpentryPanel(
            final IDesignSystem system,
            final int meta
    ) {
        final DesignBlock block = DesignHelper.getDesignBlock(system, meta);
        block.setPanel();
        return block;
    }

    @Override
    public void registerItemsAndBlocks() {
        blockCarpentry = BlockRegistration.CARPENTRY.get();
        blockPanel = BlockRegistration.CARPENTRY_PANEL.get();
        blockStained = BlockRegistration.STAINED_GLASS.get();

        MinecraftForge.EVENT_BUS.register(blockCarpentry);
    }
    
    @Override
    public void doInit() {
        CarpentryWoodMaterial.registerAll();
    }
}
