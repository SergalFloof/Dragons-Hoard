
package dragonshoard.arboretum.design;

import dragonshoard.arboretum.api.arboriculture.CarpentryManager;
import dragonshoard.arboretum.api.design.IDesignSystem;
import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.design.blocks.DesignBlock;
import dragonshoard.arboretum.design.carpentry.CarpentryInterface;
import dragonshoard.arboretum.design.carpentry.CarpentryWoodMaterial;
import dragonshoard.arboretum.modules.BlankForestryModule;
import dragonshoard.arboretum.modules.ForestryModuleUids;

@ForestryModule(
        moduleID = ForestryModuleUids.CARPENTRY,
        containerID = Constants.ASSETS,
        name = "Carpentry",
        unlocalizedDescription = "dragonshoard.arboretum.module.carpentry"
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
