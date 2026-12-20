package dragonshoard.arboretum.botany.modules;


import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;

import dragonshoard.arboretum.api.botany.gardening.EnumAcidity;
import dragonshoard.arboretum.api.botany.gardening.EnumMoisture;
import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.botany.Botany;
import dragonshoard.arboretum.botany.farming.CircuitGarden;
import dragonshoard.arboretum.botany.items.EnumTubeInsulate;
import dragonshoard.arboretum.botany.items.EnumTubeMaterial;
import dragonshoard.arboretum.botany.items.ItemInsulatedTube;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.items.EnumElectronTube;
import dragonshoard.arboretum.core.items.ItemElectronTube;
import dragonshoard.arboretum.core.modules.BotanyModuleUIDs;
import dragonshoard.arboretum.core.utils.RecipeUtil;
import dragonshoard.arboretum.modules.BlankForestryModule;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.resources.ResourceLocation;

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
                        Constants.ASSETS,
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
    	

        // Keep client model registration.
        Botany.proxy.registerItem(insulatedTube);
    }

    @Override
    public void doInit() {
    	insulatedTube = ItemRegistration.BOTANY_INSULATED_TUBE.get();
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

        RecipeUtil recipeUtil = new RecipeUtil(Constants.MOD_ID);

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