
package dragonshoard.arboretum.botany.modules;

import java.awt.Color;
import java.lang.reflect.Method;
import java.util.Set;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import dragonshoard.arboretum.api.apiculture.FlowerManager;
import dragonshoard.arboretum.api.botany.BotanyAPI;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerChromosome;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerColor;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerStage;
import dragonshoard.arboretum.api.botany.genetics.IFlower;
import dragonshoard.arboretum.api.botany.genetics.IFlowerRoot;
import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.api.storage.BackpackManager;
import dragonshoard.arboretum.api.storage.IBackpackInterface;
import dragonshoard.arboretum.botany.Botany;
import dragonshoard.arboretum.botany.blocks.BlockFlower;
import dragonshoard.arboretum.botany.core.BotanyCore;
import dragonshoard.arboretum.botany.genetics.FlowerBreedingSystem;
import dragonshoard.arboretum.botany.genetics.FlowerColorMutations;
import dragonshoard.arboretum.botany.genetics.FlowerDefinition;
import dragonshoard.arboretum.botany.genetics.FlowerFactory;
import dragonshoard.arboretum.botany.genetics.allele.AlleleEffectNone;
import dragonshoard.arboretum.botany.items.ItemFlowerGE;
import dragonshoard.arboretum.botany.recipes.StainedGlassRecipe;
import dragonshoard.arboretum.botany.tile.TileEntityFlower;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.genetics.alleles.AlleleHelper;
import dragonshoard.arboretum.core.genetics.alleles.EnumAllele;
import dragonshoard.arboretum.core.modules.BotanyModuleUIDs;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.arboretum.core.utils.RecipeUtil;
import dragonshoard.arboretum.modules.BlankForestryModule;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.arboretum.registration.ItemRegistration;
import dragonshoard.arboretum.registration.LegacyRecipeRegistry;
import dragonshoard.arboretum.storage.BackpackDefinition;
import dragonshoard.core.world.CoreBlockEntityUtil;

@ForestryModule(
        moduleID = BotanyModuleUIDs.FLOWERS,
        containerID = Constants.BOTANY_MOD_ID,
        name = "Flowers",
        unlocalizedDescription = "botany.module.flowers"
)
public class ModuleFlowers extends BlankForestryModule {

    public static final AlleleEffectNone alleleEffectNone =
            new AlleleEffectNone();

    @Nullable
    public static Item botanistBackpack;

    public static BlockFlower flower;
    public static ItemFlowerGE flowerItem;
    public static ItemFlowerGE seed;
    public static ItemFlowerGE pollen;

    public static IBreedingSystem flowerBreedingSystem;



    @Override
    public Set<ResourceLocation> getDependencyUids() {
        return Set.of(
                new ResourceLocation(
                        Constants.ASSETS,
                        ForestryModuleUids.CORE
                ),
                new ResourceLocation(
                        Constants.BOTANY_MOD_ID,
                        BotanyModuleUIDs.CORE
                ),
                new ResourceLocation(
                        Constants.BOTANY_MOD_ID,
                        BotanyModuleUIDs.GARDENING
                )
        );
    }



    @Override
    public void setupAPI() {
        BotanyAPI.flowerFactory = new FlowerFactory();

        AlleleManager.alleleRegistry.registerSpeciesRoot(
                BotanyCore.getFlowerRoot()
        );
    }


@Override
public void registerItemsAndBlocks() {
    AlleleManager.alleleRegistry.registerAllele(alleleEffectNone);

    FlowerColorMutations.registerFlowerColorMutations();
    FlowerDefinition.preInitFlowers();

    // Register the botanist backpack when the Arboretum backpacks module
    // is enabled.
    if (ForestryAPI.moduleManager.isModuleEnabled(
            Constants.ASSETS,
            ForestryModuleUids.BACKPACKS
    )) {
        IBackpackInterface backpackInterface =
                BackpackManager.backpackInterface;

        Predicate<ItemStack> filter =
                backpackInterface.createNaturalistBackpackFilter(
                        "rootFlowers"
                );

        BackpackDefinition definition = new BackpackDefinition(
                new Color(0xf6e83e),
                Color.WHITE,
                filter
        );

        backpackInterface.registerBackpackDefinition(
                "botanist",
                definition
        );

        ItemRegistration.register(
                "botanist_bag",
                () -> {
                    Item backpack =
                            backpackInterface.createNaturalistBackpack(
                                    "botanist",
                                    BotanyCore.getFlowerRoot()
                            );

                    botanistBackpack = backpack;
                    Botany.proxy.registerItem(backpack);

                    return backpack;
                }
        );
    } else {
        botanistBackpack = null;
    }

    flowerItem = new ItemFlowerGE(
            "itemflower",
            EnumFlowerStage.FLOWER,
            ""
    );

    pollen = new ItemFlowerGE(
            "pollen",
            EnumFlowerStage.POLLEN,
            "pollen"
    );

    seed = new ItemFlowerGE(
            "seed",
            EnumFlowerStage.SEED,
            "germling"
    );

    ItemRegistration.register("itemflower", () -> flowerItem);
    ItemRegistration.register("botany_pollen", () -> pollen);
    ItemRegistration.register("seed", () -> seed);

    // Preserve client model registration.
    Botany.proxy.registerItem(flowerItem);
    Botany.proxy.registerItem(pollen);
    Botany.proxy.registerItem(seed);
}


    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(this);

        flowerBreedingSystem = new FlowerBreedingSystem();

        ForestryManagerBase.getManager(ManagerGenetics.class).registerBreedingSystem(
                flowerBreedingSystem
        );
    }

    @Override
    public void doInit() {
    	
    	flower = BlockRegistration.BOTANY_FLOWER.get();

    	// Preserve client-side block model registration.
    	Botany.proxy.registerBlock(flower);
        if (!ForestryAPI.moduleManager.isModuleEnabled(
        		Constants.ASSETS,
                ForestryModuleUids.APICULTURE
        )) {
            try {
                AlleleHelper helper = AlleleHelper.getInstance();

                Method createAlleles = AlleleHelper.class.getDeclaredMethod(
                        "createAlleles",
                        Class.class,
                        IChromosomeType[].class
                );

                createAlleles.setAccessible(true);

                registerSharedAlleles(
                        createAlleles,
                        helper,
                        EnumAllele.Fertility.class,
                        EnumFlowerChromosome.FERTILITY
                );

                registerSharedAlleles(
                        createAlleles,
                        helper,
                        EnumAllele.Territory.class,
                        EnumFlowerChromosome.TERRITORY
                );

                if (!ForestryAPI.moduleManager.isModuleEnabled(
                		Constants.ASSETS,
                        ForestryModuleUids.LEPIDOPTEROLOGY
                )) {
                    registerSharedAlleles(
                            createAlleles,
                            helper,
                            EnumAllele.Tolerance.class,
                            EnumFlowerChromosome.TEMPERATURE_TOLERANCE,
                            EnumFlowerChromosome.HUMIDITY_TOLERANCE
                    );

                    registerSharedAlleles(
                            createAlleles,
                            helper,
                            EnumAllele.Lifespan.class,
                            EnumFlowerChromosome.LIFESPAN
                    );
                }
            } catch (Exception exception) {
                throw new IllegalStateException(
                        "Failed to create shared Arboretum alleles",
                        exception
                );
            }
        }
        AlleleHelper.getInstance();

        FlowerColorMutations.registerFlowerColorAlleles();
        FlowerDefinition.initFlowers();

        RecipeUtil recipeUtil =
                new RecipeUtil(Constants.MOD_ID);

        // Two pigments of any flower color and black dye produce two black pigments.
        ItemStack blackPigment = new ItemStack(
                ItemRegistration.BOTANY_PIGMENT.get(),
                2
        );
        blackPigment.setDamageValue(EnumFlowerColor.Black.ordinal());

        recipeUtil.addShapelessRecipe(
                "pigment_black",
                blackPigment,
                ItemRegistration.BOTANY_PIGMENT.get(),
                ItemRegistration.BOTANY_PIGMENT.get(),
                Items.BLACK_DYE
        );

        // One custom recipe preserves the pigment's color metadata.
        LegacyRecipeRegistry.addRecipe(
                new StainedGlassRecipe(
                        new ResourceLocation(Constants.MOD_ID, "stained_glass"),
                        CraftingBookCategory.MISC
                )
        );

        if (FlowerManager.flowerRegistry != null) {
            FlowerManager.flowerRegistry.registerAcceptableFlower(
                    flower,
                    FlowerManager.FlowerTypeVanilla
            );
        }

        if (botanistBackpack != null) {
            recipeUtil.addRecipe(
                    "botanist_backpack",
                    botanistBackpack,
                    "X#X",
                    "VYZ",
                    "X#X",
                    '#', Blocks.WHITE_WOOL,
                    'X', Items.STRING,
                    'V', ModuleGardening.soilMeter,
                    'V', ModuleGardening.soilMeter,
                    'Z', new ItemStack[] {
                            new ItemStack(ModuleGardening.trowelWood),
                            new ItemStack(ModuleGardening.trowelStone),
                            new ItemStack(ModuleGardening.trowelIron),
                            new ItemStack(ModuleGardening.trowelDiamond),
                            new ItemStack(ModuleGardening.trowelGold)
                    },
                    'Y', "chestWood"
            );
        }
    }

    private static void registerSharedAlleles(
            Method method,
            AlleleHelper helper,
            Class<?> alleleClass,
            IChromosomeType... chromosomes
    ) throws Exception {
        method.invoke(
                helper,
                alleleClass,
                (Object) chromosomes
        );
    }

    @SubscribeEvent
    public void onShearFlower(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();

        ItemStack heldItem = player.getItemInHand(
                InteractionHand.MAIN_HAND
        );

        if (heldItem.isEmpty()) {
            return;
        }

        BlockEntity blockEntity = event.getLevel().getBlockEntity(
                event.getPos()
        );

        if (!(blockEntity instanceof TileEntityFlower flowerTile)) {
            return;
        }

        if (heldItem.is(Items.SHEARS)) {
            if (flowerTile.onShear()) {
                heldItem.hurtAndBreak(
                        1,
                        player,
                        entity -> entity.broadcastBreakEvent(
                                InteractionHand.MAIN_HAND
                        )
                );
            }
        } else if (heldItem.getItem() == pollen) {
            IFlower pollenFlower =
                    BotanyCore.getFlowerRoot().getMember(heldItem);

            if (pollenFlower != null
                    && flowerTile.canMateWith(pollenFlower)) {

                flowerTile.mateWith(pollenFlower);

                if (!player.getAbilities().instabuild) {
                    heldItem.shrink(1);
                }
            }
        }
    }

    @SubscribeEvent
    public void plantVanilla(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (!(event.getLevel() instanceof Level level)) {
            return;
        }

        BlockPos pos = event.getPos();

        if (!BotanyCore.getGardening().isSoil(
                level.getBlockState(pos.below()).getBlock()
        )) {
            return;
        }

        IFlowerRoot flowerRoot = BotanyCore.getFlowerRoot();

        ItemStack mainHand = player.getItemInHand(
                InteractionHand.MAIN_HAND
        );

        IFlower flower = flowerRoot.getConversion(mainHand);

        if (flower == null) {
            ItemStack offHand = player.getItemInHand(
                    InteractionHand.OFF_HAND
            );

            flower = flowerRoot.getConversion(offHand);
        }

        if (flower != null) {
            GameProfile owner = player.getGameProfile();
            flowerRoot.plant(level, pos, flower, owner);
        }
    }

    @SubscribeEvent
    public void onBonemeal(BonemealEvent event) {
        Level level = event.getLevel();

        TileEntityFlower flowerTile = CoreBlockEntityUtil.getTile(
                level,
                event.getPos(),
                TileEntityFlower.class
        );

        if (flowerTile != null && flowerTile.onBonemeal()) {
            event.setResult(Event.Result.ALLOW);
        }
    }
}
