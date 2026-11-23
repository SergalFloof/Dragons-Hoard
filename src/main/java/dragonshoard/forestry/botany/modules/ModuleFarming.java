package dragonshoard.forestry.botany.modules;


import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.core.utils.RecipeUtil;
import dragonshoard.forestry.api.botany.gardening.EnumAcidity;
import dragonshoard.forestry.api.botany.gardening.EnumMoisture;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.botany.Botany;
import dragonshoard.forestry.botany.farming.CircuitGarden;
import dragonshoard.forestry.botany.items.EnumTubeInsulate;
import dragonshoard.forestry.botany.items.EnumTubeMaterial;
import dragonshoard.forestry.botany.items.ItemInsulatedTube;
import dragonshoard.forestry.botany.registration.BotanyItemRegistration;
import dragonshoard.forestry.core.items.EnumElectronTube;
import dragonshoard.forestry.core.items.ItemElectronTube;
import dragonshoard.forestry.core.modules.BotanyModuleUIDs;
import dragonshoard.forestry.registration.ItemRegistration;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import dragonshoard.forestry.modules.ForestryModuleUids;

@ForestryModule(
    moduleID = BotanyModuleUIDs.FARMING,
    containerID = Constants.BOTANY_MOD_ID,
    name = "Farming",
    unlocalizedDescription = "botany.module.farming"
)
public class ModuleFarming extends BlankForestryModule {

    public ItemInsulatedTube insulatedTube;

    public ModuleFarming() {
        super();
    }
    
    @Override
    public Set<ResourceLocation> getDependencyUids() {
        return Set.of(
                new ResourceLocation(
                        Constants.MOD_ID,
                        ForestryModuleUids.CORE
                ),
                new ResourceLocation(
                        Constants.BOTANY_MOD_ID,
                        BotanyModuleUIDs.CORE
                )
        );
    }

    @Override
    public void registerItemsAndBlocks() {
        insulatedTube = new ItemInsulatedTube();

        BotanyItemRegistration.register(
                "insulated_tube",
                insulatedTube
        );

        // Keep client model registration.
        Botany.proxy.registerItem(insulatedTube);
    }

    @Override
    public void doInit() {
        ItemStack yellow = new ItemStack(Blocks.DANDELION);
        ItemStack red = new ItemStack(Blocks.POPPY);
        ItemStack blue = new ItemStack(Blocks.CORNFLOWER);

        for (boolean manual : new boolean[]{true, false}) {
            for (boolean fertilised : new boolean[]{true, false}) {
                for (EnumMoisture moisture : EnumMoisture.values()) {
                    ItemStack icon;

                    if (moisture == EnumMoisture.DRY) {
                        icon = yellow;
                    } else if (moisture == EnumMoisture.NORMAL) {
                        icon = red;
                    } else {
                        icon = blue;
                    }

                    int insulate = 2 - moisture.ordinal();

                    if (fertilised) {
                        insulate += 3;
                    }

                    createGardenCircuit(
                        moisture, null, manual, fertilised,
                        insulate, 0, icon
                    );

                    createGardenCircuit(
                        moisture, EnumAcidity.ACID, manual, fertilised,
                        insulate, 1, icon
                    );

                    createGardenCircuit(
                        moisture, EnumAcidity.NEUTRAL, manual, fertilised,
                        insulate, 2, icon
                    );

                    createGardenCircuit(
                        moisture, EnumAcidity.ALKALINE, manual, fertilised,
                        insulate, 3, icon
                    );
                }
            }
        }

        RecipeUtil recipeUtil = new RecipeUtil(Constants.BOTANY_MOD_ID);

        for (EnumTubeMaterial mat : EnumTubeMaterial.VALUES) {
            for (EnumTubeInsulate insulate : EnumTubeInsulate.VALUES) {
            	ItemStack tubes = new ItemStack(insulatedTube, 2);
            	tubes.setDamageValue(mat.ordinal() + 128 * insulate.ordinal());

                ItemStack insulateStack = ItemInsulatedTube.getInsulateStack(tubes);

                ItemElectronTube electronTube =
                    (ItemElectronTube) ItemRegistration.THERMIONIC_TUBES.get();

                ItemStack forestryTube = electronTube.get(
                    EnumElectronTube.valueOf(mat.name()),
                    1
                );

                String recipeName = "thermionic_tubes_"
                    + insulate.getUid() + "_" + mat.getUid();

                recipeUtil.addShapelessRecipe(
                    recipeName,
                    tubes,
                    forestryTube,
                    forestryTube,
                    insulateStack
                );
            }
        }
    }

    private void createGardenCircuit(
        EnumMoisture moisture,
        EnumAcidity acidity,
        boolean manual,
        boolean fertilised,
        int insulation,
        int material,
        ItemStack icon
    ) {
        ItemStack recipe = createTubeStack(
            1,
            material + 128 * insulation
        );

        new CircuitGarden(
            moisture,
            acidity,
            manual,
            fertilised,
            recipe,
            icon
        );
    }

    private ItemStack createTubeStack(int count, int damage) {
        ItemStack stack = new ItemStack(insulatedTube, count);
        stack.setDamageValue(damage);
        return stack;
    }
}