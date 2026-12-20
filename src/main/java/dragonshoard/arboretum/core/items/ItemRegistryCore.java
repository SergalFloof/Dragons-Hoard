
package dragonshoard.arboretum.core.items;

import dragonshoard.arboretum.core.circuits.ItemCircuitBoard;
import dragonshoard.arboretum.core.genetics.ItemResearchNote;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.world.item.ItemStack;

public class ItemRegistryCore extends ItemRegistry {

    /* Fertilizer */
    public final ItemForestry compost;
    public final ItemFertilizer fertilizerCompound;

    /* Gems */
    public final ItemForestry apatite;

    /* Research */
    public final ItemResearchNote researchNote;

    /* Analyzer */
    public final ItemAlyzer portableAlyzer;

    /* Ingots */
    public final ItemStack ingotCopper;
    public final ItemStack ingotTin;
    public final ItemStack ingotBronze;

    /* Tools */
    public final ItemWrench wrench;
    public final ItemPipette pipette;

    /* Packaged Tools */
    public final ItemForestry carton;
    public final ItemForestry brokenBronzePickaxe;
    public final ItemForestry brokenBronzeShovel;
    public final ItemForestryTool bronzePickaxe;
    public final ItemForestryTool bronzeShovel;
    public final ItemAssemblyKit kitShovel;
    public final ItemAssemblyKit kitPickaxe;

    /* Machine Parts */
    public final ItemForestry sturdyCasing;
    public final ItemForestry hardenedCasing;
    public final ItemForestry impregnatedCasing;
    public final ItemForestry flexibleCasing;

    public final ItemStack gearBronze;
    public final ItemStack gearCopper;
    public final ItemStack gearTin;

    /* Soldering */
    public final ItemSolderingIron solderingIron;
    public final ItemCircuitBoard circuitboards;
    public final ItemElectronTube tubes;

    /* Armor */
    public final ItemArmorNaturalist spectacles;

    /* Peat */
    public final ItemForestry peat;
    public final ItemForestry ash;
    public final ItemForestry bituminousPeat;

    /* Moistener */
    public final ItemForestry mouldyWheat;
    public final ItemForestry decayingWheat;
    public final ItemForestry mulch;

    /* Rainmaker */
    public final ItemForestry iodineCharge;
    public final ItemForestry phosphor;

    /* Misc */
    public final ItemCraftingMaterial craftingMaterial;
    public final ItemForestry stickImpregnated;
    public final ItemForestry woodPulp;
    public final ItemForestry beeswax;
    public final ItemForestry refractoryWax;
    public final ItemFruit fruits;

    public ItemRegistryCore() {

        /* Fertilizer */
        compost = (ItemForestry) ItemRegistration.COMPOST.get();
        fertilizerCompound =
                (ItemFertilizer) ItemRegistration.FERTILIZER_COMPOUND.get();

        /* Gems */
        apatite = (ItemForestry) ItemRegistration.APATITE.get();

        /* Research */
        researchNote =
                (ItemResearchNote) ItemRegistration.RESEARCH_NOTE.get();

        /* Analyzer */
        portableAlyzer =
                (ItemAlyzer) ItemRegistration.PORTABLE_ALYZER.get();

        /* Ingots */
        ingotCopper = new ItemStack(ItemRegistration.INGOT_COPPER.get());
        ingotTin = new ItemStack(ItemRegistration.INGOT_TIN.get());
        ingotBronze = new ItemStack(ItemRegistration.INGOT_BRONZE.get());

        /* Tools */
        wrench = (ItemWrench) ItemRegistration.WRENCH.get();
        pipette = (ItemPipette) ItemRegistration.PIPETTE.get();

        /* Machine Parts */
        sturdyCasing =
                (ItemForestry) ItemRegistration.STURDY_CASING.get();

        hardenedCasing =
                (ItemForestry) ItemRegistration.HARDENED_CASING.get();

        impregnatedCasing =
                (ItemForestry) ItemRegistration.IMPREGNATED_CASING.get();

        flexibleCasing =
                (ItemForestry) ItemRegistration.FLEXIBLE_CASING.get();

        gearBronze = new ItemStack(ItemRegistration.GEAR_BRONZE.get());
        gearCopper = new ItemStack(ItemRegistration.GEAR_COPPER.get());
        gearTin = new ItemStack(ItemRegistration.GEAR_TIN.get());

        /* Soldering */
        solderingIron =
                (ItemSolderingIron) ItemRegistration.SOLDERING_IRON.get();

        circuitboards =
                (ItemCircuitBoard) ItemRegistration.CIRCUIT_BOARDS.get();

        tubes =
                (ItemElectronTube) ItemRegistration.THERMIONIC_TUBES.get();

        /* Armor */
        spectacles =
                (ItemArmorNaturalist) ItemRegistration.NATURALIST_HELMET.get();

        /* Peat */
        peat = (ItemForestry) ItemRegistration.PEAT.get();
        ash = (ItemForestry) ItemRegistration.ASH.get();

        bituminousPeat =
                (ItemForestry) ItemRegistration.BITUMINOUS_PEAT.get();

        /* Packaging */
        carton = (ItemForestry) ItemRegistration.CARTON.get();

        brokenBronzePickaxe =
                (ItemForestry) ItemRegistration.BROKEN_BRONZE_PICKAXE.get();

        brokenBronzeShovel =
                (ItemForestry) ItemRegistration.BROKEN_BRONZE_SHOVEL.get();

        bronzePickaxe =
                (ItemForestryTool) ItemRegistration.BRONZE_PICKAXE.get();

        bronzeShovel =
                (ItemForestryTool) ItemRegistration.BRONZE_SHOVEL.get();

        kitShovel =
                (ItemAssemblyKit) ItemRegistration.KIT_SHOVEL.get();

        kitPickaxe =
                (ItemAssemblyKit) ItemRegistration.KIT_PICKAXE.get();

        /* Moistener */
        mouldyWheat =
                (ItemForestry) ItemRegistration.MOULDY_WHEAT.get();

        decayingWheat =
                (ItemForestry) ItemRegistration.DECAYING_WHEAT.get();

        mulch = (ItemForestry) ItemRegistration.MULCH.get();

        /* Rainmaker */
        iodineCharge =
                (ItemForestry) ItemRegistration.IODINE_CAPSULE.get();

        phosphor =
                (ItemForestry) ItemRegistration.PHOSPHOR.get();

        /* Misc */
        craftingMaterial =
                (ItemCraftingMaterial) ItemRegistration.CRAFTING_MATERIAL.get();

        stickImpregnated =
                (ItemForestry) ItemRegistration.IMPREGNATED_STICK.get();

        woodPulp =
                (ItemForestry) ItemRegistration.WOOD_PULP.get();

        beeswax =
                (ItemForestry) ItemRegistration.BEESWAX.get();

        refractoryWax =
                (ItemForestry) ItemRegistration.REFRACTORY_WAX.get();

        fruits = (ItemFruit) ItemRegistration.FRUITS.get();
    }
}
