
package dragonshoard.forestry.genetics.modules;

import java.util.Set;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.MachineGroup;
import dragonshoard.forestry.core.machines.inventory.ValidatorSprite;
import dragonshoard.forestry.core.utils.RecipeUtil;
import dragonshoard.forestry.genetics.Genetics;
import dragonshoard.forestry.genetics.item.GeneticsItems;
import dragonshoard.forestry.genetics.machine.AdvGeneticMachine;
import dragonshoard.forestry.genetics.machine.GeneticMachine;
import dragonshoard.forestry.genetics.machine.LaboratoryMachine;
import dragonshoard.forestry.genetics.machine.acclimatiser.Acclimatiser;
import dragonshoard.forestry.genetics.machine.incubator.Incubator;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.registration.ItemRegistration;
import dragonshoard.forestry.registration.MachineRegistrationDebug;
import dragonshoard.forestry.core.circuits.ItemCircuitBoard;
import dragonshoard.forestry.core.circuits.EnumCircuitBoardType;
import dragonshoard.forestry.api.modules.ForestryModule;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

@ForestryModule(
        moduleID = GeneticsModuleUIDs.MACHINES,
        containerID = Constants.GENETICS_MOD_ID,
        name = "Machines",
        unlocalizedDescription = "genetics.module.machines"
)
public class ModuleMachine extends BlankForestryModule {

    private static ValidatorSprite spriteSequencer;
    private static ValidatorSprite spriteSerum;
    private static ValidatorSprite spriteEnzyme;
    private static ValidatorSprite spriteDye;
    private static ValidatorSprite spriteBacteria;
    private static ValidatorSprite spriteNugget;

    private static MachineGroup packageGenetic;
    private static MachineGroup packageAdvGenetic;
    private static MachineGroup packageLabMachine;

    public static ValidatorSprite getSpriteSequencer() {
        return spriteSequencer;
    }

    public static ValidatorSprite getSpriteSerum() {
        return spriteSerum;
    }

    public static ValidatorSprite getSpriteEnzyme() {
        return spriteEnzyme;
    }

    public static ValidatorSprite getSpriteDye() {
        return spriteDye;
    }

    public static ValidatorSprite getSpriteBacteria() {
        return spriteBacteria;
    }

    public static ValidatorSprite getSpriteNugget() {
        return spriteNugget;
    }

    public static MachineGroup getPackageGenetic() {
        return packageGenetic;
    }

    public static MachineGroup getPackageAdvGenetic() {
        return packageAdvGenetic;
    }

    public static MachineGroup getPackageLabMachine() {
        return packageLabMachine;
    }

    @Override
    public Set<ResourceLocation> getDependencyUids() {
        return Set.of(
                new ResourceLocation(
                        Constants.ASSETS,
                        ForestryModuleUids.CORE
                ),
                new ResourceLocation(
                        Constants.GENETICS_MOD_ID,
                        GeneticsModuleUIDs.CORE
                )
        );
    }

    @Override
    public void preInit() {

        spriteSequencer = new ValidatorSprite(
        		Constants.GENETICS_MOD_ID,
                "validator/sequencer.0",
                "validator/sequencer.1"
        );

        spriteSerum = new ValidatorSprite(
        		Constants.GENETICS_MOD_ID,
                "validator/serum.0",
                "validator/serum.1"
        );

        spriteEnzyme = new ValidatorSprite(
        		Constants.GENETICS_MOD_ID,
                "validator/enzyme.0",
                "validator/enzyme.1"
        );

        spriteDye = new ValidatorSprite(
        		Constants.GENETICS_MOD_ID,
                "validator/dye.0",
                "validator/dye.1"
        );

        spriteNugget = new ValidatorSprite(
        		Constants.GENETICS_MOD_ID,
                "validator/nugget.0",
                "validator/nugget.1"
        );

        spriteBacteria = new ValidatorSprite(
        		Constants.GENETICS_MOD_ID,
                "validator/bacteria.0",
                "validator/bacteria.1"
        );
    }

    @Override
    public void doInit() {
        Incubator.addRecipes();

        RecipeUtil recipeUtil =
                new RecipeUtil(Constants.MOD_ID);

        Acclimatiser.setupRecipes();

        Object[] standardCircuit = {
                ItemCircuitBoard.createStack(EnumCircuitBoardType.ENHANCED, 1)
        };

        Object[] advCircuit = {
                GeneticsItems.IntegratedCircuit.get(1)
        };

        // Modern equivalents of the old OreDictionary gear names.
        String ironGear = "forge:gears/iron";
        String goldGear = "forge:gears/gold";
        String diamondGear = "forge:gears/diamond";

        for (Object circuit : standardCircuit) {
            recipeUtil.addRecipe(
                    "incubator",
                    LaboratoryMachine.Incubator.get(1),
                    "gFg",
                    "cCc",
                    "aPa",
                    'C', GeneticsItems.LaboratoryCasing.get(1),
                    'F', Blocks.FURNACE,
                    'c', circuit,
                    'g', Blocks.GLASS_PANE,
                    'P', "gearBronze",
                    'a', ironGear
            );

            Item analyzer = ItemRegistration.PORTABLE_ALYZER.get();

            recipeUtil.addRecipe(
                    "analyzer",
                    LaboratoryMachine.Analyser.get(1),
                    "gBg",
                    "cCc",
                    "aPa",
                    'C', GeneticsItems.LaboratoryCasing.get(1),
                    'B', analyzer,
                    'c', circuit,
                    'g', Blocks.GLASS_PANE,
                    'P', "gearBronze",
                    'a', GeneticsItems.DNADye.get(1)
            );

            recipeUtil.addRecipe(
                    "genepool",
                    LaboratoryMachine.Genepool.get(1),
                    "gBg",
                    "cCc",
                    "aPa",
                    'C', GeneticsItems.LaboratoryCasing.get(1),
                    'B', "gearBronze",
                    'c', circuit,
                    'g', Blocks.GLASS_PANE,
                    'P', "gearBronze",
                    'a', Blocks.GLASS
            );

            recipeUtil.addRecipe(
                    "acclimatizer",
                    LaboratoryMachine.Acclimatiser.get(1),
                    "gBg",
                    "cCc",
                    "aPa",
                    'C', GeneticsItems.LaboratoryCasing.get(1),
                    'B', Items.LAVA_BUCKET,
                    'c', circuit,
                    'g', Blocks.GLASS_PANE,
                    'P', "gearBronze",
                    'a', Items.WATER_BUCKET
            );
        }

        for (Object circuit : advCircuit) {
            recipeUtil.addRecipe(
                    "isolator",
                    GeneticMachine.Isolator.get(1),
                    "gBg",
                    "cCc",
                    "aPa",
                    'C', GeneticsItems.LaboratoryCasing.get(1),
                    'B', goldGear,
                    'c', circuit,
                    'g', Items.GOLD_NUGGET,
                    'P', "gearBronze",
                    'a', GeneticsItems.Enzyme.get(1)
            );

            recipeUtil.addRecipe(
                    "polymeriser",
                    GeneticMachine.Polymeriser.get(1),
                    "gBg",
                    "cCc",
                    "gPg",
                    'C', GeneticsItems.LaboratoryCasing.get(1),
                    'B', ironGear,
                    'c', circuit,
                    'g', Items.GOLD_NUGGET,
                    'P', "gearBronze"
            );

            recipeUtil.addRecipe(
                    "sequencer",
                    GeneticMachine.Sequencer.get(1),
                    "gBg",
                    "cCc",
                    "aPa",
                    'C', GeneticsItems.LaboratoryCasing.get(1),
                    'B', "gearBronze",
                    'c', circuit,
                    'g', Items.GOLD_NUGGET,
                    'P', "gearBronze",
                    'a', GeneticsItems.FluorescentDye.get(1)
            );

            recipeUtil.addRecipe(
                    "inoculator",
                    GeneticMachine.Inoculator.get(1),
                    "gBg",
                    "cCc",
                    "aPa",
                    'C', GeneticsItems.LaboratoryCasing.get(1),
                    'B', diamondGear,
                    'c', circuit,
                    'g', Items.GOLD_NUGGET,
                    'P', "gearBronze",
                    'a', Items.EMERALD
            );
        }

        recipeUtil.addRecipe(
                "splicer",
                AdvGeneticMachine.Splicer.get(1),
                "gBg",
                "cCc",
                "aPa",
                'C', GeneticsItems.IntegratedCasing.get(1),
                'B', diamondGear,
                'c', GeneticsItems.IntegratedCPU.get(1),
                'g', Items.GOLD_NUGGET,
                'P', "gearBronze",
                'a', Items.BLAZE_ROD
        );

        recipeUtil.addRecipe(
                "lab_machine",
                LaboratoryMachine.LabMachine.get(1),
                "igi",
                "gCg",
                "igi",
                'C', GeneticsItems.LaboratoryCasing.get(1),
                'i', "ingotIron",
                'g', Blocks.GLASS_PANE
        );
    }
    
    @Override
    public void registerItemsAndBlocks() {
        MachineRegistrationDebug.log(
                "Genetics ModuleMachine registration reached"
        );

        MachineRegistrationDebug.log("Creating dragons_hoard:machine");
        packageGenetic = new MachineGroup(
        		Constants.GENETICS_MOD_ID,
                Genetics.instance.getProxy(),
                "machine",
                "machine",
                GeneticMachine.values()
        );

        MachineRegistrationDebug.log("Creating dragons_hoard:lab_machine");
        packageLabMachine = new MachineGroup(
        		Constants.GENETICS_MOD_ID,
                Genetics.instance.getProxy(),
                "machine.lab_machine",
                "lab_machine",
                LaboratoryMachine.values()
        );

        MachineRegistrationDebug.log("Creating dragons_hoard:adv_machine");
        packageAdvGenetic = new MachineGroup(
        		Constants.GENETICS_MOD_ID,
                Genetics.instance.getProxy(),
                "machine.adv_machine",
                "adv_machine",
                AdvGeneticMachine.values()
        );
    }
}
