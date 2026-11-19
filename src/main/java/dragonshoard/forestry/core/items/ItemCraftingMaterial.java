package dragonshoard.forestry.core.items;

import java.util.Locale;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;

public class ItemCraftingMaterial extends ItemForestry implements IItemModelRegister {

    private static final String MATERIAL_TAG = "ForestryCraftingMaterial";
    private static final String CUSTOM_MODEL_DATA = "CustomModelData";

    private static final String[] DEFINITION = {
            "pulsating_dust",
            "pulsating_mesh",
            "silk_wisp",
            "woven_silk",
            "dissipation_charge",
            "ice_shard",
            "scented_paneling",
            "camouflaged_paneling"
    };

    public ItemCraftingMaterial() {
        super(new Item.Properties().stacksTo(64));
    }

    public static ItemStack createStack(String material, int amount) {
        ItemStack stack = new ItemStack(
        		dragonshoard.forestry.registration.ItemRegistration.CRAFTING_MATERIAL.get(),
                amount
        );

        for (int i = 0; i < DEFINITION.length; i++) {
            if (DEFINITION[i].equals(material)) {
                CompoundTag tag = stack.getOrCreateTag();
                tag.putString(MATERIAL_TAG, material);
                tag.putInt(CUSTOM_MODEL_DATA, i + 1);
                return stack;
            }
        }

        throw new IllegalArgumentException("Unknown crafting material: " + material);
    }

    private static int getMaterialIndex(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }

        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(MATERIAL_TAG)) {
            return 0;
        }

        String material = tag.getString(MATERIAL_TAG);

        for (int i = 0; i < DEFINITION.length; i++) {
            if (DEFINITION[i].equals(material)) {
                return i;
            }
        }

        return 0;
    }

    public static String getMaterialName(ItemStack stack) {
        return DEFINITION[getMaterialIndex(stack)];
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(
                "item.dragonshoard.forestry.crafting_material." + getMaterialName(stack)
        );
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
        // All crafting materials share one item. The item model JSON uses
        // CustomModelData overrides to select the individual material models.
        manager.registerItemModel(item, 0, "crafting_material");
    }

    public ItemStack getPulsatingDust() {
        return createStack("pulsating_dust", 1);
    }

    public ItemStack getPulsatingMesh() {
        return createStack("pulsating_mesh", 1);
    }

    public ItemStack getSilkWisp() {
        return createStack("silk_wisp", 1);
    }

    public ItemStack getWovenSilk() {
        return createStack("woven_silk", 1);
    }

    public ItemStack getDissipationCharge() {
        return createStack("dissipation_charge", 1);
    }

    public ItemStack getIceShard(int amount) {
        return createStack("ice_shard", amount);
    }

    public ItemStack getScentedPaneling() {
        return createStack("scented_paneling", 1);
    }

    public ItemStack getCamouflagedPaneling() {
        return getCamouflagedPaneling(1);
    }

    public ItemStack getCamouflagedPaneling(int stackSize) {
        return createStack("camouflaged_paneling", stackSize);
    }

    public static String[] getDefinitions() {
        return DEFINITION.clone();
    }
}