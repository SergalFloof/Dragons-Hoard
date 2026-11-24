
package dragonshoard.binnie.extratrees.modules;

import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.blocks.BlockCarpentry;
import dragonshoard.binnie.extratrees.blocks.BlockCarpentryPanel;
import dragonshoard.binnie.extratrees.blocks.BlockStainedDesign;
import dragonshoard.binnie.extratrees.carpentry.CarpentryInterface;
import dragonshoard.binnie.extratrees.registration.ExtraTreesBlockRegistration;
import dragonshoard.forestry.api.arboriculture.CarpentryManager;
import dragonshoard.forestry.api.design.IDesignSystem;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;
import dragonshoard.forestry.design.DesignHelper;
import dragonshoard.forestry.design.blocks.DesignBlock;
import dragonshoard.forestry.design.items.ItemDesign;
import dragonshoard.forestry.modules.BlankForestryModule;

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
        blockCarpentry = new BlockCarpentry("carpentry");
        blockPanel = new BlockCarpentryPanel();
        blockStained = new BlockStainedDesign();

        ExtraTreesBlockRegistration.register(
                "carpentry",
                blockCarpentry,
                new ItemDesign(blockCarpentry)
        );

        ExtraTreesBlockRegistration.register(
                "carpentry_panel",
                blockPanel,
                new ItemDesign(blockPanel)
        );

        ExtraTreesBlockRegistration.register(
                "stained_glass",
                blockStained,
                new ItemDesign(blockStained)
        );

        ExtraTrees.proxy.registerBlock(
                blockCarpentry,
                new ItemDesign(blockCarpentry)
        );

        ExtraTrees.proxy.registerBlock(
                blockPanel,
                new ItemDesign(blockPanel)
        );

        ExtraTrees.proxy.registerBlock(
                blockStained,
                new ItemDesign(blockStained)
        );

        MinecraftForge.EVENT_BUS.register(blockCarpentry);
    }
}
