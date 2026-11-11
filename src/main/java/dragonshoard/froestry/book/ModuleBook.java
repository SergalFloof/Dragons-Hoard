package forestry.book;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.DistExecutor;

import forestry.api.modules.ForestryModule;
import forestry.book.proxy.ProxyBook;
import forestry.book.proxy.ProxyBookClient;
import forestry.core.config.Constants;
import forestry.core.recipes.RecipeUtil;
import forestry.core.utils.OreDictUtil;
import forestry.lepidopterology.ModuleLepidopterology;
import forestry.modules.BlankForestryModule;
import forestry.modules.ForestryModuleUids;
import forestry.modules.ModuleHelper;
import forestry.modules.ModuleManager;
import forestry.registration.ItemRegistration;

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