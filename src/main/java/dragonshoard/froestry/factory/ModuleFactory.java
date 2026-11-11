
package forestry.factory;

import com.google.common.collect.Maps;

import java.util.Map;
import java.util.Set;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import forestry.api.circuits.ChipsetManager;
import forestry.api.circuits.CircuitSocketType;
import forestry.api.circuits.ICircuitLayout;
import forestry.api.core.ForestryAPI;
import forestry.api.fuels.EngineCopperFuel;
import forestry.api.fuels.FermenterFuel;
import forestry.api.fuels.FuelManager;
import forestry.api.fuels.MoistenerFuel;
import forestry.api.fuels.RainSubstrate;
import forestry.api.modules.ForestryModule;
import forestry.api.recipes.RecipeManagers;

import forestry.core.ModuleCore;
import forestry.core.circuits.CircuitLayout;
import forestry.core.circuits.Circuits;
import forestry.core.config.Constants;
import forestry.core.items.EnumElectronTube;
import forestry.core.items.ItemRegistryCore;
import forestry.core.network.IPacketRegistry;
import forestry.core.utils.datastructures.DummyMap;
import forestry.core.utils.datastructures.FluidMap;
import forestry.core.utils.datastructures.ItemStackMap;

import forestry.factory.circuits.CircuitSpeedUpgrade;
import forestry.factory.network.PacketRegistryFactory;

import forestry.factory.recipes.CarpenterRecipeManager;
import forestry.factory.recipes.CentrifugeRecipeManager;
import forestry.factory.recipes.FabricatorRecipeManager;
import forestry.factory.recipes.FabricatorSmeltingRecipeManager;
import forestry.factory.recipes.FermenterRecipeManager;
import forestry.factory.recipes.MoistenerRecipeManager;
import forestry.factory.recipes.SqueezerRecipeManager;
import forestry.factory.recipes.StillRecipeManager;

import forestry.modules.BlankForestryModule;
import forestry.modules.ForestryModuleUids;

import forestry.registration.FluidRegistration;
import forestry.registration.recipes.FactoryRecipeRegistration;

@ForestryModule(
        containerID = Constants.MOD_ID,
        moduleID = ForestryModuleUids.FACTORY,
        name = "Factory",
        author = "SirSengir",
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
    public void addLootPoolNames(Set<String> lootPoolNames) {
        lootPoolNames.add("forestry_factory_items");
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
                        "forestry.machine.upgrade"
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
