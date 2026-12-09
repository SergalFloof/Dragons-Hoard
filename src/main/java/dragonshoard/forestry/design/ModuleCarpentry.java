
package dragonshoard.forestry.design;

import dragonshoard.forestry.api.arboriculture.CarpentryManager;
import dragonshoard.forestry.api.design.IDesignSystem;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.design.blocks.DesignBlock;
import dragonshoard.forestry.design.carpentry.CarpentryInterface;
import dragonshoard.forestry.design.carpentry.CarpentryWoodMaterial;
import dragonshoard.forestry.modules.BlankForestryModule;

@ForestryModule(
        moduleID = ForestryModuleUids.CARPENTRY,
        containerID = Constants.ASSETS,
        name = "Carpentry",
        unlocalizedDescription = "dragonshoard.forestry.module.carpentry"
)
public class ModuleCarpentry extends BlankForestryModule {

    static {
        CarpentryManager.carpentryInterface = new CarpentryInterface();
    }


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
    public void doInit() {
        CarpentryWoodMaterial.registerAll();
    }
}
