package dragonshoard.forestry.book;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.DistExecutor;

import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.book.proxy.ProxyBook;
import dragonshoard.forestry.book.proxy.ProxyBookClient;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.recipes.RecipeUtil;
import dragonshoard.forestry.core.utils.OreDictUtil;
import dragonshoard.forestry.lepidopterology.ModuleLepidopterology;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.modules.ModuleHelper;
import dragonshoard.forestry.modules.ModuleManager;
import dragonshoard.forestry.registration.ItemRegistration;

@ForestryModule(
        containerID = Constants.MOD_ID,
        moduleID = ForestryModuleUids.BOOK,
        name = "Book",
        author = "Nedelosk",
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