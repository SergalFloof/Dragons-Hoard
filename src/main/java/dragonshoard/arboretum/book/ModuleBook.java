package dragonshoard.arboretum.book;

import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.book.proxy.ProxyBook;
import dragonshoard.arboretum.book.proxy.ProxyBookClient;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.recipes.RecipeUtil;
import dragonshoard.arboretum.core.utils.OreDictUtil;
import dragonshoard.arboretum.lepidopterology.ModuleLepidopterology;
import dragonshoard.arboretum.modules.BlankForestryModule;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.modules.ModuleHelper;
import dragonshoard.arboretum.modules.ModuleManager;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.DistExecutor;

@ForestryModule(
        containerID = Constants.ASSETS,
        moduleID = ForestryModuleUids.BOOK,
        name = "Book",
        url = Constants.URL,
        unlocalizedDescription = "for.module.book.description"
)
public class ModuleBook extends BlankForestryModule {

    public static final ProxyBook proxy = DistExecutor.safeRunForDist(
            () -> ProxyBookClient::new,
            () -> ProxyBook::new
    );


    @Override
    public void setupAPI() {
        proxy.setupAPI();
    }



    @Override
    public void preInit() {
        proxy.preInit();
        MinecraftForge.EVENT_BUS.register(new EventHandlerBook());
    }

    @Override
    public void registerRecipes() {
        RecipeUtil.addShapelessRecipe(
                "book_honey",
                new ItemStack(ItemRegistration.BOOK_FORESTER.get()),
                Items.BOOK,
                OreDictUtil.DROP_HONEY
        );

        RecipeUtil.addShapelessRecipe(
                "book_tree",
                new ItemStack(ItemRegistration.BOOK_FORESTER.get()),
                Items.BOOK,
                OreDictUtil.TREE_SAPLING
        );

        if (ModuleHelper.isEnabled(ForestryModuleUids.LEPIDOPTEROLOGY)) {
            RecipeUtil.addShapelessRecipe(
                    "book_butterfly",
                    new ItemStack(ItemRegistration.BOOK_FORESTER.get()),
                    Items.BOOK,
                    ItemRegistration.BUTTERFLY_GE.get()
            );
        }
    }

    @Override
    public void postInit() {
        ModuleManager.getInternalHandler().runBookInit();
    }
}