
package dragonshoard.forestry.botany.modules;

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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import dragonshoard.forestry.api.apiculture.FlowerManager;
import dragonshoard.forestry.api.botany.BotanyAPI;
import dragonshoard.forestry.api.botany.genetics.EnumFlowerChromosome;
import dragonshoard.forestry.api.botany.genetics.EnumFlowerStage;
import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.api.botany.genetics.IFlower;
import dragonshoard.forestry.api.botany.genetics.IFlowerRoot;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.storage.BackpackManager;
import dragonshoard.forestry.api.storage.IBackpackInterface;

import dragonshoard.forestry.botany.Botany;
import dragonshoard.forestry.botany.blocks.BlockFlower;
import dragonshoard.forestry.botany.core.BotanyCore;
import dragonshoard.forestry.botany.genetics.FlowerBreedingSystem;
import dragonshoard.forestry.botany.genetics.FlowerColorMutations;
import dragonshoard.forestry.botany.genetics.FlowerDefinition;
import dragonshoard.forestry.botany.genetics.FlowerFactory;
import dragonshoard.forestry.botany.genetics.allele.AlleleEffectNone;
import dragonshoard.forestry.botany.items.ItemFlowerGE;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;
import dragonshoard.forestry.botany.tile.TileEntityFlower;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.blocks.TileEntityMetadata;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.genetics.alleles.AlleleHelper;
import dragonshoard.forestry.core.genetics.alleles.EnumAllele;
import dragonshoard.forestry.core.modules.BotanyModuleUIDs;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.core.tiles.TileUtil;
import dragonshoard.forestry.core.utils.RecipeUtil;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.storage.BackpackDefinition;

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

    // Register the botanist backpack when the Forestry backpacks module
    // is enabled.
    if (ForestryAPI.moduleManager.isModuleEnabled(
            "forestry",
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
                        "Failed to create shared Forestry alleles",
                        exception
                );
            }
        }
        AlleleHelper.getInstance();

        FlowerColorMutations.registerFlowerColorAlleles();
        FlowerDefinition.initFlowers();

        RecipeUtil recipeUtil =
                new RecipeUtil(Constants.MOD_ID);

        // Two pigments and black dye produce two black pigments.
        ItemStack blackPigment = new ItemStack(
                ItemRegistration.BOTANY_PIGMENT.get(),
                2
        );
        blackPigment.setDamageValue(EnumFlowerColor.Black.ordinal());

        ItemStack anyPigment = new ItemStack(
                ItemRegistration.BOTANY_PIGMENT.get()
        );

        recipeUtil.addShapelessRecipe(
                "pigment_black",
                blackPigment,
                anyPigment.copy(),
                anyPigment.copy(),
                Items.BLACK_DYE
        );

        // Four glass blocks around the matching pigment produce four stained-glass blocks.
        for (EnumFlowerColor color : EnumFlowerColor.values()) {
            ItemStack pigment = new ItemStack(
                    ItemRegistration.BOTANY_PIGMENT.get()
            );
            pigment.setDamageValue(color.ordinal());

            ItemStack stainedGlass = TileEntityMetadata.getItemStack(
                    BlockRegistration.BOTANY_STAINED_GLASS.get(),
                    color.ordinal()
            );
            stainedGlass.setCount(4);

            recipeUtil.addRecipe(
                    "stained_glass_" + color.getSerializedName(),
                    stainedGlass,
                    " g ",
                    "gpg",
                    " g ",
                    'g', Blocks.GLASS,
                    'p', pigment
            );
        }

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

        TileEntityFlower flowerTile = TileUtil.getTile(
                level,
                event.getPos(),
                TileEntityFlower.class
        );

        if (flowerTile != null && flowerTile.onBonemeal()) {
            event.setResult(Event.Result.ALLOW);
        }
    }
}
