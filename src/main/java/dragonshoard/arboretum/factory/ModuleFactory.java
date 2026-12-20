
package dragonshoard.arboretum.factory;

import com.google.common.collect.Maps;

import java.util.Map;
import java.util.Set;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import dragonshoard.arboretum.api.circuits.ChipsetManager;
import dragonshoard.arboretum.api.circuits.CircuitSocketType;
import dragonshoard.arboretum.api.circuits.ICircuitLayout;
import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.fuels.EngineCopperFuel;
import dragonshoard.arboretum.api.fuels.FermenterFuel;
import dragonshoard.arboretum.api.fuels.FuelManager;
import dragonshoard.arboretum.api.fuels.MoistenerFuel;
import dragonshoard.arboretum.api.fuels.RainSubstrate;
import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.api.recipes.RecipeManagers;
import dragonshoard.arboretum.core.ModuleCore;
import dragonshoard.arboretum.core.circuits.CircuitLayout;
import dragonshoard.arboretum.core.circuits.Circuits;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.items.EnumElectronTube;
import dragonshoard.arboretum.core.items.ItemRegistryCore;
import dragonshoard.arboretum.core.machines.BlockMachine;
import dragonshoard.arboretum.core.machines.MachineGroup;
import dragonshoard.arboretum.core.network.IPacketRegistry;
import dragonshoard.arboretum.core.utils.datastructures.ItemStackMap;
import dragonshoard.arboretum.factory.circuits.CircuitSpeedUpgrade;
import dragonshoard.arboretum.factory.network.PacketRegistryFactory;
import dragonshoard.arboretum.factory.recipes.BreweryRecipeManager;
import dragonshoard.arboretum.factory.recipes.CarpenterRecipeManager;
import dragonshoard.arboretum.factory.recipes.CentrifugeRecipeManager;
import dragonshoard.arboretum.factory.recipes.DistilleryRecipeManager;
import dragonshoard.arboretum.factory.recipes.FabricatorRecipeManager;
import dragonshoard.arboretum.factory.recipes.FabricatorSmeltingRecipeManager;
import dragonshoard.arboretum.factory.recipes.FermenterRecipeManager;
import dragonshoard.arboretum.factory.recipes.FruitPressRecipeManager;
import dragonshoard.arboretum.factory.recipes.LumbermillRecipeManager;
import dragonshoard.arboretum.factory.recipes.MoistenerRecipeManager;
import dragonshoard.arboretum.factory.recipes.SqueezerRecipeManager;
import dragonshoard.arboretum.factory.recipes.StillRecipeManager;
import dragonshoard.arboretum.modules.BlankForestryModule;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.registration.FluidRegistration;
import dragonshoard.arboretum.registration.recipes.FactoryRecipeRegistration;
import dragonshoard.core.util.datastructures.DummyMap;
import dragonshoard.core.util.datastructures.FluidMap;

@ForestryModule(
        containerID = Constants.ASSETS,
        moduleID = ForestryModuleUids.FACTORY,
        name = "Factory",
        url = Constants.URL,
        unlocalizedDescription = "for.module.factory.description",
        lootTable = "factory"
)
public class ModuleFactory extends BlankForestryModule {

    public static final Map<String, Boolean> MACHINE_ENABLED =
            Maps.newHashMap();

    public static boolean machineEnabled(String machineName) {
        Boolean enabled = MACHINE_ENABLED.get(machineName);
        return enabled != null && enabled;
    }

    private static boolean recipeManagersRefreshedFromConfig;
    
    public static BlockMachine blockMachine;

    @Override
    public void setupAPI() {
        setupRecipeManagers();
        setupFuelManager();
    }

    /**
     * Machine settings are loaded after module setup during mod construction.
     * Refresh the managers once the common configuration has been applied,
     * before any module registers its recipes.
     */
    public static void refreshRecipeManagersFromConfig() {
        if (recipeManagersRefreshedFromConfig) {
            return;
        }

        setupRecipeManagers();

        // Fuel registries are also created before the machine configuration
        // is loaded. Rebuild the machine-dependent registries now that the
        // enabled-machine settings are known. Their entries are registered
        // later in preInit(), after the item registry has been initialized.
        setupMachineFuelManagers();

        recipeManagersRefreshedFromConfig = true;
    }

    private static void setupRecipeManagers() {
        RecipeManagers.carpenterManager =
                machineEnabled(MachineUIDs.CARPENTER)
                        ? new CarpenterRecipeManager()
                        : new DummyManagers.DummyCarpenterManager();

        RecipeManagers.centrifugeManager =
                machineEnabled(MachineUIDs.CENTRIFUGE)
                        ? new CentrifugeRecipeManager()
                        : new DummyManagers.DummyCentrifugeManager();

        RecipeManagers.fabricatorManager =
                machineEnabled(MachineUIDs.FABRICATOR)
                        ? new FabricatorRecipeManager()
                        : new DummyManagers.DummyFabricatorManager();

        RecipeManagers.fabricatorSmeltingManager =
                machineEnabled(MachineUIDs.FABRICATOR)
                        ? new FabricatorSmeltingRecipeManager()
                        : new DummyManagers.DummyFabricatorSmeltingManager();

        RecipeManagers.fermenterManager =
                machineEnabled(MachineUIDs.FERMENTER)
                        ? new FermenterRecipeManager()
                        : new DummyManagers.DummyFermenterManager();

        RecipeManagers.moistenerManager =
                machineEnabled(MachineUIDs.MOISTENER)
                        ? new MoistenerRecipeManager()
                        : new DummyManagers.DummyMoistenerManager();

        RecipeManagers.squeezerManager =
                machineEnabled(MachineUIDs.SQUEEZER)
                        ? new SqueezerRecipeManager()
                        : new DummyManagers.DummySqueezerManager();

        RecipeManagers.stillManager =
                machineEnabled(MachineUIDs.STILL)
                        ? new StillRecipeManager()
                        : new DummyManagers.DummyStillManager();
        RecipeManagers.breweryManager =
                machineEnabled(MachineUIDs.BREWERY)
                        ? new BreweryRecipeManager()
                        : new DummyManagers.DummyBreweryManager();

        RecipeManagers.distilleryManager =
                machineEnabled(MachineUIDs.DISTILLERY)
                        ? new DistilleryRecipeManager()
                        : new DummyManagers.DummyDistilleryManager();

        RecipeManagers.fruitPressManager =
                machineEnabled(MachineUIDs.FRUIT_PRESS)
                        ? new FruitPressRecipeManager()
                        : new DummyManagers.DummyFruitPressManager();

        RecipeManagers.lumbermillManager =
                machineEnabled(MachineUIDs.LUMBERMILL)
                        ? new LumbermillRecipeManager()
                        : new DummyManagers.DummyLumbermillManager();
    }

    @Override
    public void disabledSetupAPI() {
        RecipeManagers.carpenterManager =
                new DummyManagers.DummyCarpenterManager();

        RecipeManagers.centrifugeManager =
                new DummyManagers.DummyCentrifugeManager();

        RecipeManagers.fabricatorManager =
                new DummyManagers.DummyFabricatorManager();

        RecipeManagers.fabricatorSmeltingManager =
                new DummyManagers.DummyFabricatorSmeltingManager();

        RecipeManagers.fermenterManager =
                new DummyManagers.DummyFermenterManager();

        RecipeManagers.moistenerManager =
                new DummyManagers.DummyMoistenerManager();

        RecipeManagers.squeezerManager =
                new DummyManagers.DummySqueezerManager();

        RecipeManagers.stillManager =
                new DummyManagers.DummyStillManager();
        RecipeManagers.breweryManager =
                new DummyManagers.DummyBreweryManager();

        RecipeManagers.distilleryManager =
                new DummyManagers.DummyDistilleryManager();

        RecipeManagers.fruitPressManager =
                new DummyManagers.DummyFruitPressManager();

        RecipeManagers.lumbermillManager =
                new DummyManagers.DummyLumbermillManager();

        setupFuelManager();
    }

    private static void setupMachineFuelManagers() {
        FuelManager.fermenterFuel =
                machineEnabled(MachineUIDs.FERMENTER)
                        ? new ItemStackMap<>()
                        : new DummyMap<>();

        FuelManager.moistenerResource =
                machineEnabled(MachineUIDs.MOISTENER)
                        ? new ItemStackMap<>()
                        : new DummyMap<>();

        FuelManager.rainSubstrate =
                machineEnabled(MachineUIDs.RAINMAKER)
                        ? new ItemStackMap<>()
                        : new DummyMap<>();
    }

    private static void setupFuelManager() {
        setupMachineFuelManagers();

        FuelManager.bronzeEngineFuel = new FluidMap<>();
        FuelManager.copperEngineFuel = new ItemStackMap<>();
        FuelManager.generatorFuel = new FluidMap<>();
    }

    @Override
    public IPacketRegistry getPacketRegistry() {
        return new PacketRegistryFactory();
    }

    @Override
    public void preInit() {
        ItemRegistryCore coreItems = ModuleCore.getItems();

        registerFermenterFuels(coreItems);
        registerMoistenerResources(coreItems);
        registerCopperEngineFuels(coreItems);
        registerRainmakerSubstrates(coreItems);

        // Fluid-based Bronze Engine fuels are registered centrally.
        FluidRegistration.registerEngineFuels();

        ICircuitLayout machineUpgradeLayout =
                new CircuitLayout(
                        "machine.upgrade",
                        CircuitSocketType.MACHINE
                );

        ChipsetManager.circuitRegistry.registerLayout(
                machineUpgradeLayout
        );
    }

    private static void registerFermenterFuels(
            ItemRegistryCore coreItems) {

        ItemStack fertilizerCompound =
                coreItems.fertilizerCompound.getItemStack();

        FuelManager.fermenterFuel.put(
                fertilizerCompound,
                new FermenterFuel(
                        fertilizerCompound,
                        ForestryAPI.activeMode.getIntegerSetting(
                                "fermenter.value.fertilizer"
                        ),
                        ForestryAPI.activeMode.getIntegerSetting(
                                "fermenter.cycles.fertilizer"
                        )
                )
        );

        ItemStack fertilizerBio =
                coreItems.compost.getItemStack();

        FuelManager.fermenterFuel.put(
                fertilizerBio,
                new FermenterFuel(
                        fertilizerBio,
                        ForestryAPI.activeMode.getIntegerSetting(
                                "fermenter.value.compost"
                        ),
                        ForestryAPI.activeMode.getIntegerSetting(
                                "fermenter.cycles.compost"
                        )
                )
        );

        ItemStack mulch = coreItems.mulch.getItemStack();

        FuelManager.fermenterFuel.put(
                mulch,
                new FermenterFuel(
                        mulch,
                        ForestryAPI.activeMode.getIntegerSetting(
                                "fermenter.value.mulch"
                        ),
                        ForestryAPI.activeMode.getIntegerSetting(
                                "fermenter.cycles.mulch"
                        )
                )
        );
    }

    private static void registerMoistenerResources(
            ItemRegistryCore coreItems) {

        ItemStack wheat = new ItemStack(Items.WHEAT);
        ItemStack mouldyWheat =
                coreItems.mouldyWheat.getItemStack();
        ItemStack decayingWheat =
                coreItems.decayingWheat.getItemStack();
        ItemStack mulch = coreItems.mulch.getItemStack();

        FuelManager.moistenerResource.put(
                wheat,
                new MoistenerFuel(wheat, mouldyWheat, 0, 300)
        );

        FuelManager.moistenerResource.put(
                mouldyWheat,
                new MoistenerFuel(mouldyWheat, decayingWheat, 1, 600)
        );

        FuelManager.moistenerResource.put(
                decayingWheat,
                new MoistenerFuel(decayingWheat, mulch, 2, 900)
        );
    }

    private static void registerCopperEngineFuels(
            ItemRegistryCore coreItems) {

        ItemStack peat = coreItems.peat.getItemStack();

        FuelManager.copperEngineFuel.put(
                peat,
                new EngineCopperFuel(
                        peat,
                        Constants.ENGINE_COPPER_FUEL_VALUE_PEAT,
                        Constants.ENGINE_COPPER_CYCLE_DURATION_PEAT
                )
        );

        ItemStack bituminousPeat =
                coreItems.bituminousPeat.getItemStack();

        FuelManager.copperEngineFuel.put(
                bituminousPeat,
                new EngineCopperFuel(
                        bituminousPeat,
                        Constants.ENGINE_COPPER_FUEL_VALUE_BITUMINOUS_PEAT,
                        Constants.ENGINE_COPPER_CYCLE_DURATION_BITUMINOUS_PEAT
                )
        );
    }

    private static void registerRainmakerSubstrates(
            ItemRegistryCore coreItems) {

        ItemStack iodineCharge =
                coreItems.iodineCharge.getItemStack();

        ItemStack dissipationCharge =
                coreItems.craftingMaterial.getDissipationCharge();

        FuelManager.rainSubstrate.put(
                iodineCharge,
                new RainSubstrate(
                        iodineCharge,
                        Constants.RAINMAKER_RAIN_DURATION_IODINE,
                        0.01F
                )
        );

        FuelManager.rainSubstrate.put(
                dissipationCharge,
                new RainSubstrate(
                        dissipationCharge,
                        0.075F
                )
        );
    }
    
    @Override
    public void registerItemsAndBlocks() {
        MachineGroup machineGroup = new MachineGroup(
                Constants.ASSETS,
                "machine",
                "machine",
                FactoryMachine.values()
        );

        blockMachine = machineGroup.getBlock();
    }

    @Override
    public void addLootPoolNames(Set<String> lootPoolNames) {
        lootPoolNames.add("arboretum_factory_items");
    }

    @Override
    public void registerTriggers() {
        // FactoryTriggers.initialize();
    }

    @Override
    public void doInit() {
        Circuits.machineSpeedUpgrade1 =
                new CircuitSpeedUpgrade(
                        "machine.speed.boost.1",
                        0.125F,
                        0.05F
                );

        Circuits.machineSpeedUpgrade2 =
                new CircuitSpeedUpgrade(
                        "machine.speed.boost.2",
                        0.250F,
                        0.10F
                );

        Circuits.machineEfficiencyUpgrade1 =
                new CircuitSpeedUpgrade(
                        "machine.efficiency.1",
                        0.0F,
                        -0.10F
                );
    }

    @Override
    public void registerRecipes() {
        FactoryRecipeRegistration.register();

        ICircuitLayout machineUpgradeLayout =
                ChipsetManager.circuitRegistry.getLayout(
                        "dragonshoard.arboretum.machine.upgrade"
                );

        if (machineUpgradeLayout != null) {
            ItemRegistryCore coreItems = ModuleCore.getItems();

            ChipsetManager.solderManager.addRecipe(
                    machineUpgradeLayout,
                    coreItems.tubes.get(EnumElectronTube.EMERALD, 1),
                    Circuits.machineSpeedUpgrade1
            );

            ChipsetManager.solderManager.addRecipe(
                    machineUpgradeLayout,
                    coreItems.tubes.get(EnumElectronTube.BLAZE, 1),
                    Circuits.machineSpeedUpgrade2
            );

            ChipsetManager.solderManager.addRecipe(
                    machineUpgradeLayout,
                    coreItems.tubes.get(EnumElectronTube.GOLD, 1),
                    Circuits.machineEfficiencyUpgrade1
            );
        }
    }
}
