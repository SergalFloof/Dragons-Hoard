package dragonshoard.compat;

import dragonshoard.DragonsHoard;
import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.arboriculture.ICharcoalManager;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.arboriculture.charcoal.jei.CharcoalJeiRecipeType;
import dragonshoard.arboretum.arboriculture.charcoal.jei.CharcoalPileWallCategory;
import dragonshoard.arboretum.arboriculture.genetics.TreeGenome;
import dragonshoard.arboretum.core.ModuleCore;
import dragonshoard.arboretum.core.blocks.BlockRegistryCore;
import dragonshoard.arboretum.core.circuits.EnumCircuitBoardType;
import dragonshoard.arboretum.core.circuits.ItemCircuitBoard;
import dragonshoard.arboretum.core.genetics.Genome;
import dragonshoard.arboretum.core.items.ItemCraftingMaterial;
import dragonshoard.arboretum.core.items.ItemFruit;
import dragonshoard.arboretum.core.items.ItemOverlay;
import dragonshoard.arboretum.core.items.ItemRegistryCore;
import dragonshoard.arboretum.factory.MachineUIDs;
import dragonshoard.arboretum.factory.ModuleFactory;
import dragonshoard.arboretum.factory.gui.GuiBottler;
import dragonshoard.arboretum.factory.gui.GuiCarpenter;
import dragonshoard.arboretum.factory.gui.GuiCentrifuge;
import dragonshoard.arboretum.factory.gui.GuiFabricator;
import dragonshoard.arboretum.factory.gui.GuiFermenter;
import dragonshoard.arboretum.factory.gui.GuiMoistener;
import dragonshoard.arboretum.factory.gui.GuiSqueezer;
import dragonshoard.arboretum.factory.gui.GuiStill;
import dragonshoard.arboretum.factory.recipes.jei.bottler.BottlerRecipeCategory;
import dragonshoard.arboretum.factory.recipes.jei.bottler.BottlerRecipeMaker;
import dragonshoard.arboretum.factory.recipes.jei.carpenter.CarpenterRecipeCategory;
import dragonshoard.arboretum.factory.recipes.jei.carpenter.CarpenterRecipeMaker;
import dragonshoard.arboretum.factory.recipes.jei.centrifuge.CentrifugeRecipeCategory;
import dragonshoard.arboretum.factory.recipes.jei.centrifuge.CentrifugeRecipeMaker;
import dragonshoard.arboretum.factory.recipes.jei.fabricator.FabricatorRecipeCategory;
import dragonshoard.arboretum.factory.recipes.jei.fabricator.FabricatorRecipeMaker;
import dragonshoard.arboretum.factory.recipes.jei.fermenter.FermenterRecipeCategory;
import dragonshoard.arboretum.factory.recipes.jei.fermenter.FermenterRecipeMaker;
import dragonshoard.arboretum.factory.recipes.jei.moistener.MoistenerRecipeCategory;
import dragonshoard.arboretum.factory.recipes.jei.moistener.MoistenerRecipeMaker;
import dragonshoard.arboretum.factory.recipes.jei.rainmaker.RainmakerRecipeCategory;
import dragonshoard.arboretum.factory.recipes.jei.rainmaker.RainmakerRecipeMaker;
import dragonshoard.arboretum.factory.recipes.jei.squeezer.SqueezerRecipeCategory;
import dragonshoard.arboretum.factory.recipes.jei.squeezer.SqueezerRecipeMaker;
import dragonshoard.arboretum.factory.recipes.jei.still.StillRecipeCategory;
import dragonshoard.arboretum.factory.recipes.jei.still.StillRecipeMaker;
import dragonshoard.arboretum.farming.compat.FarmingInfoRecipeCategory;
import dragonshoard.arboretum.farming.compat.FarmingInfoRecipeMaker;
import dragonshoard.arboretum.farming.models.EnumFarmBlockTexture;
import dragonshoard.arboretum.lepidopterology.genetics.ButterflyGenome;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.modules.ModuleHelper;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.arboretum.registration.FluidRegistration;
import dragonshoard.arboretum.registration.ItemRegistration;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fluids.FluidStack;

@JeiPlugin
public class JEI implements IModPlugin {

    private static final ResourceLocation ID =
            new ResourceLocation(DragonsHoard.MOD_ID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        List<FluidStack> forestryFluids = new ArrayList<>();
        for (var entry : FluidRegistration.getEntries().values()) {
            forestryFluids.add(new FluidStack(
                    entry.source.get(),
                    1000
            ));
        }

        jeiRuntime.getIngredientManager().addIngredientsAtRuntime(
                ForgeTypes.FLUID_STACK,
                forestryFluids
        );
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        if (ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)) {
            IIngredientSubtypeInterpreter<net.minecraft.world.item.ItemStack> beeSubtypeInterpreter = (stack, context) -> {
                IAlleleSpecies species = Genome.getSpeciesDirectly(
                        BeeManager.beeRoot,
                        stack
                );
                return species == null
                        ? IIngredientSubtypeInterpreter.NONE
                        : species.getUID();
            };

            registration.registerSubtypeInterpreter(
                    ItemRegistration.BEE_DRONE_GE.get(),
                    beeSubtypeInterpreter
            );
            registration.registerSubtypeInterpreter(
                    ItemRegistration.BEE_PRINCESS_GE.get(),
                    beeSubtypeInterpreter
            );
            registration.registerSubtypeInterpreter(
                    ItemRegistration.BEE_QUEEN_GE.get(),
                    beeSubtypeInterpreter
            );
        }

        registration.registerSubtypeInterpreter(
                ItemRegistration.CRAFTING_MATERIAL.get(),
                (stack, context) -> ItemCraftingMaterial.getMaterialName(stack)
        );
        registration.registerSubtypeInterpreter(
                ItemRegistration.CIRCUIT_BOARDS.get(),
                (stack, context) -> ItemCircuitBoard.getBoardType(stack).name()
        );
        for (var item : ItemRegistration.ITEMS.getEntries()) {
            if (item.get() instanceof ItemOverlay) {
                registration.registerSubtypeInterpreter(
                        item.get(),
                        (stack, context) -> ((ItemOverlay) stack.getItem()).getSubtypeUid(stack)
                );
            }
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.ARBORICULTURE)) {
            registration.registerSubtypeInterpreter(
                    ItemRegistration.SAPLING.get(),
                    (stack, context) -> TreeGenome.getSpecies(stack).getUID()
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.LEPIDOPTEROLOGY)) {
            IIngredientSubtypeInterpreter<ItemStack> butterflySubtypeInterpreter =
                    (stack, context) -> ButterflyGenome.getSpecies(stack).getUID();
            registration.registerSubtypeInterpreter(ItemRegistration.BUTTERFLY_GE.get(), butterflySubtypeInterpreter);
            registration.registerSubtypeInterpreter(ItemRegistration.CATERPILLAR_GE.get(), butterflySubtypeInterpreter);
            registration.registerSubtypeInterpreter(ItemRegistration.COCOON_GE.get(), butterflySubtypeInterpreter);
        }
        registration.registerSubtypeInterpreter(
                ItemRegistration.FRUITS.get(),
                (stack, context) -> ItemFruit.getFruit(stack).getSerializedName()
        );

        if (ModuleHelper.isEnabled(ForestryModuleUids.FARMING)) {
            registration.registerSubtypeInterpreter(
                    dragonshoard.arboretum.registration.BlockRegistration.FARM.get().asItem(),
                    (stack, context) -> {
                        EnumFarmBlockTexture texture =
                                EnumFarmBlockTexture.getFromCompound(stack.getTag());

                        // Farm blocks are not damageable items, so
                        // ItemStack#getDamageValue() always reports zero.
                        // Read the legacy metadata stored in the raw tag.
                        int farmBlockType = stack.hasTag()
                                ? stack.getTag().getInt("Damage")
                                : 0;

                        return farmBlockType + "." + texture.getUid();
                    }
            );
        }
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        if (ModuleHelper.isEnabled(ForestryModuleUids.CHARCOAL)) {
            registration.addRecipeCategories(
                    new CharcoalPileWallCategory(
                            registration.getJeiHelpers().getGuiHelper()
                    )
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FARMING)) {
            registration.addRecipeCategories(
                    new FarmingInfoRecipeCategory(
                            registration.getJeiHelpers().getGuiHelper()
                    )
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.CARPENTER)) {
            registration.addRecipeCategories(
                    new CarpenterRecipeCategory(registration.getJeiHelpers().getGuiHelper())
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.FABRICATOR)) {
            registration.addRecipeCategories(
                    new FabricatorRecipeCategory(registration.getJeiHelpers().getGuiHelper())
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.BOTTLER)) {
            registration.addRecipeCategories(
                    new BottlerRecipeCategory(registration.getJeiHelpers().getGuiHelper())
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.FERMENTER)) {
            registration.addRecipeCategories(
                    new FermenterRecipeCategory(registration.getJeiHelpers().getGuiHelper())
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.SQUEEZER)) {
            registration.addRecipeCategories(
                    new SqueezerRecipeCategory(registration.getJeiHelpers().getGuiHelper())
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.STILL)) {
            registration.addRecipeCategories(
                    new StillRecipeCategory(
                            registration.getJeiHelpers().getGuiHelper()
                    )
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.RAINMAKER)) {
            registration.addRecipeCategories(
                    new RainmakerRecipeCategory(
                            registration.getJeiHelpers().getGuiHelper()
                    )
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.CENTRIFUGE)) {
            registration.addRecipeCategories(
                    new CentrifugeRecipeCategory(
                            registration.getJeiHelpers().getGuiHelper()
                    )
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.MOISTENER)) {
            registration.addRecipeCategories(
                    new MoistenerRecipeCategory(
                            registration.getJeiHelpers().getGuiHelper()
                    )
            );
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registerForestryDescriptions(registration);

        if (ModuleHelper.isEnabled(ForestryModuleUids.CHARCOAL)) {
            ICharcoalManager charcoalManager = TreeManager.charcoalManager;
            if (charcoalManager != null) {
                registration.addRecipes(
                        CharcoalJeiRecipeType.RECIPE_TYPE,
                        new ArrayList<>(charcoalManager.getWalls())
                );
            }
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FARMING)) {
            registration.addRecipes(
                    FarmingInfoRecipeCategory.RECIPE_TYPE,
                    FarmingInfoRecipeMaker.getRecipes()
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.CARPENTER)) {
            registration.addRecipes(
                    CarpenterRecipeCategory.RECIPE_TYPE,
                    CarpenterRecipeMaker.getCarpenterRecipes()
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.FABRICATOR)) {
            registration.addRecipes(
                    FabricatorRecipeCategory.RECIPE_TYPE,
                    FabricatorRecipeMaker.getFabricatorRecipes()
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.BOTTLER)) {
            registration.addRecipes(
                    BottlerRecipeCategory.RECIPE_TYPE,
                    BottlerRecipeMaker.getBottlerRecipes(registration.getIngredientManager())
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.FERMENTER)) {
            registration.addRecipes(
                    FermenterRecipeCategory.RECIPE_TYPE,
                    FermenterRecipeMaker.getFermenterRecipes(registration.getIngredientManager())
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.SQUEEZER)) {
            registration.addRecipes(
                    SqueezerRecipeCategory.RECIPE_TYPE,
                    SqueezerRecipeMaker.getSqueezerRecipes(registration.getIngredientManager())
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.STILL)) {
            registration.addRecipes(
                    StillRecipeCategory.RECIPE_TYPE,
                    StillRecipeMaker.getStillRecipes()
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.RAINMAKER)) {
            registration.addRecipes(
                    RainmakerRecipeCategory.RECIPE_TYPE,
                    RainmakerRecipeMaker.getRecipes()
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.CENTRIFUGE)) {
            registration.addRecipes(
                    CentrifugeRecipeCategory.RECIPE_TYPE,
                    CentrifugeRecipeMaker.getCentrifugeRecipes()
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.MOISTENER)) {
            registration.addRecipes(
                    MoistenerRecipeCategory.RECIPE_TYPE,
                    MoistenerRecipeMaker.getMoistenerRecipes()
            );
        }
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.BOTTLER)) {
            registration.addRecipeClickArea(
                    GuiBottler.class, 45, 33, 26, 22, BottlerRecipeCategory.RECIPE_TYPE
            );
            registration.addRecipeClickArea(
                    GuiBottler.class, 107, 33, 26, 22, BottlerRecipeCategory.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.FERMENTER)) {
            registration.addRecipeClickArea(
                    GuiFermenter.class, 72, 40, 32, 18, FermenterRecipeCategory.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.SQUEEZER)) {
            registration.addRecipeClickArea(
                    GuiSqueezer.class, 76, 41, 43, 16, SqueezerRecipeCategory.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.CARPENTER)) {
            registration.addRecipeClickArea(
                    GuiCarpenter.class,
                    98, 48, 21, 26,
                    CarpenterRecipeCategory.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.FABRICATOR)) {
            registration.addRecipeClickArea(
                    GuiFabricator.class,
                    121, 53, 18, 18,
                    FabricatorRecipeCategory.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.STILL)) {
            registration.addRecipeClickArea(
                    GuiStill.class,
                    73, 17, 33, 57,
                    StillRecipeCategory.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.CENTRIFUGE)) {
            registration.addRecipeClickArea(
                    GuiCentrifuge.class,
                    38, 22, 38, 14,
                    CentrifugeRecipeCategory.RECIPE_TYPE
            );
            registration.addRecipeClickArea(
                    GuiCentrifuge.class,
                    38, 54, 38, 14,
                    CentrifugeRecipeCategory.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.MOISTENER)) {
            registration.addRecipeClickArea(
                    GuiMoistener.class,
                    123, 35, 19, 21,
                    MoistenerRecipeCategory.RECIPE_TYPE
            );
        }
    }

    private static void registerForestryDescriptions(
            IRecipeRegistration registration) {
        ItemRegistryCore items = ModuleCore.getItems();
        BlockRegistryCore blocks = ModuleCore.getBlocks();

        addDescription(registration, items.solderingIron);
        addDescription(registration, items.circuitboards);
        addDescription(registration, items.tubes);
        addDescription(registration, items.pipette);
        addDescription(registration, items.kitPickaxe);
        addDescription(registration, items.kitShovel);
        addDescription(registration, items.fertilizerCompound);

        addDescription(registration, blocks.analyzer);
        addDescription(registration, blocks.bogEarth);
        addDescription(registration, blocks.humus);

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.RAINTANK)) {
            addDescription(registration, BlockRegistration.RAINTANK.get());
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.WORKTABLE)) {
            addDescription(registration, BlockRegistration.WORKTABLE.get());
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)) {
            addDescription(registration, ItemRegistration.FRAME_IMPREGNATED.get(), "frames");
            addDescription(registration, ItemRegistration.FRAME_PROVEN.get(), "frames");
            addDescription(registration, ItemRegistration.FRAME_UNTREATED.get(), "frames");

            addDescription(registration, ItemRegistration.APIARIST_BOOTS.get(), "apiarist.suit");
            addDescription(registration, ItemRegistration.APIARIST_CHEST.get(), "apiarist.suit");
            addDescription(registration, ItemRegistration.APIARIST_HELMET.get(), "apiarist.suit");
            addDescription(registration, ItemRegistration.APIARIST_LEGS.get(), "apiarist.suit");

            addDescription(registration, ItemRegistration.HABITAT_LOCATOR.get());
            addDescription(registration, ItemRegistration.SCOOP.get());
            addDescription(registration, ItemRegistration.IMPRINTER.get());
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.ARBORICULTURE)) {
            addDescription(registration, ItemRegistration.GRAFTER.get());
            addDescription(registration, ItemRegistration.GRAFTER_PROVEN.get());
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.BACKPACKS)) {
            addDescription(registration, ItemRegistration.MINER_BACKPACK.get(), "miner_bag");
            addDescription(registration, ItemRegistration.MINER_BACKPACK_T2.get(), "miner_bag");
            addDescription(registration, ItemRegistration.DIGGER_BACKPACK.get(), "digger_bag");
            addDescription(registration, ItemRegistration.DIGGER_BACKPACK_T2.get(), "digger_bag");
            addDescription(registration, ItemRegistration.FORESTER_BACKPACK.get(), "forester_bag");
            addDescription(registration, ItemRegistration.FORESTER_BACKPACK_T2.get(), "forester_bag");
            addDescription(registration, ItemRegistration.HUNTER_BACKPACK.get(), "hunter_bag");
            addDescription(registration, ItemRegistration.HUNTER_BACKPACK_T2.get(), "hunter_bag");
            addDescription(registration, ItemRegistration.ADVENTURER_BACKPACK.get(), "adventurer_bag");
            addDescription(registration, ItemRegistration.ADVENTURER_BACKPACK_T2.get(), "adventurer_bag");
            addDescription(registration, ItemRegistration.BUILDER_BACKPACK.get(), "builder_bag");
            addDescription(registration, ItemRegistration.BUILDER_BACKPACK_T2.get(), "builder_bag");

            if (ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)
                    && ItemRegistration.APIARIST_BACKPACK != null) {
                addDescription(registration, ItemRegistration.APIARIST_BACKPACK.get());
            }
            if (ModuleHelper.isEnabled(ForestryModuleUids.LEPIDOPTEROLOGY)
                    && ItemRegistration.LEPIDOPTERIST_BACKPACK != null) {
                addDescription(registration, ItemRegistration.LEPIDOPTERIST_BACKPACK.get());
            }
        }
    }

    private static void addDescription(
            IRecipeRegistration registration,
            ItemLike itemLike) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(itemLike.asItem());
        if (itemId != null) {
            addDescription(registration, itemLike, itemId.getPath());
        }
    }

    private static void addDescription(
            IRecipeRegistration registration,
            ItemLike itemLike,
            String descriptionKey) {
        Item item = itemLike.asItem();
        if (item == Items.AIR) {
            return;
        }

        registration.addIngredientInfo(
                item.getDefaultInstance(),
                VanillaTypes.ITEM_STACK,
                Component.translatable(
                        "for.jei.description." + descriptionKey
                )
        );
    }

    @Override
    public void registerRecipeCatalysts(
            IRecipeCatalystRegistration registration) {

        if (ModuleHelper.isEnabled(ForestryModuleUids.CHARCOAL)) {
            registration.addRecipeCatalyst(
                    BlockRegistration.WOOD_PILE.get(),
                    CharcoalJeiRecipeType.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FARMING)) {
            registration.addRecipeCatalyst(
                    ModuleCore.getItems().circuitboards.get(
                            EnumCircuitBoardType.INTRICATE
                    ),
                    FarmingInfoRecipeCategory.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.BOTTLER)) {
            registration.addRecipeCatalyst(
                    BlockRegistration.BOTTLER.get(), BottlerRecipeCategory.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.FERMENTER)) {
            registration.addRecipeCatalyst(
                    BlockRegistration.FERMENTER.get(), FermenterRecipeCategory.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.SQUEEZER)) {
            registration.addRecipeCatalyst(
                    BlockRegistration.SQUEEZER.get(), SqueezerRecipeCategory.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.CARPENTER)) {
            registration.addRecipeCatalyst(
                    BlockRegistration.CARPENTER.get(),
                    CarpenterRecipeCategory.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.FABRICATOR)) {
            registration.addRecipeCatalyst(
                    BlockRegistration.FABRICATOR.get(),
                    FabricatorRecipeCategory.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.STILL)) {
            registration.addRecipeCatalyst(
                    BlockRegistration.STILL.get(),
                    StillRecipeCategory.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.RAINMAKER)) {
            registration.addRecipeCatalyst(
                    BlockRegistration.RAINMAKER.get(),
                    RainmakerRecipeCategory.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.CENTRIFUGE)) {
            registration.addRecipeCatalyst(
                    BlockRegistration.CENTRIFUGE.get(),
                    CentrifugeRecipeCategory.RECIPE_TYPE
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.FACTORY)
                && ModuleFactory.machineEnabled(MachineUIDs.MOISTENER)) {
            registration.addRecipeCatalyst(
                    BlockRegistration.MOISTENER.get(),
                    MoistenerRecipeCategory.RECIPE_TYPE
            );
        }


        if (ModuleHelper.isEnabled(ForestryModuleUids.WORKTABLE)) {
            registration.addRecipeCatalyst(
                    BlockRegistration.WORKTABLE.get(),
                    RecipeTypes.CRAFTING
            );
        }

        // JEI can be installed without AE2, so avoid resolving AE2 classes
        // unless the mod is actually present.
        if (!ModList.get().isLoaded("ae2")) {
            return;
        }

        try {
            Class<?> inscriberRecipeClass = Class.forName(
                    "appeng.recipes.handlers.InscriberRecipe"
            );

            Item inscriber = BuiltInRegistries.ITEM.get(
                    new ResourceLocation(DragonsHoard.MOD_ID, "advanced_inscriber")
            );
            if (inscriber == Items.AIR) {
                return;
            }

            registration.addRecipeCatalyst(
                    new ItemStack(inscriber),
                    createInscriberRecipeType(inscriberRecipeClass)
            );
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "AE2 is loaded, but its InscriberRecipe class could not be found.",
                    e
            );
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static RecipeType<?> createInscriberRecipeType(Class<?> recipeClass) {
        return RecipeType.create("ae2", "inscriber", (Class) recipeClass);
    }
}
