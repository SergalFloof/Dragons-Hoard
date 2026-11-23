
package dragonshoard.binnie.extratrees.wood;

import dragonshoard.binnie.extratrees.blocks.decor.FenceDescription;
import dragonshoard.binnie.extratrees.blocks.decor.FenceType;
import dragonshoard.binnie.extratrees.modules.ModuleWood;
import dragonshoard.binnie.extratrees.wood.planks.ExtraTreePlanks;
import dragonshoard.binnie.extratrees.wood.planks.ForestryPlanks;
import dragonshoard.binnie.extratrees.wood.planks.IPlankType;
import dragonshoard.binnie.extratrees.wood.planks.VanillaPlanks;

import dragonshoard.forestry.api.arboriculture.CarpentryManager;
import dragonshoard.forestry.api.arboriculture.IWoodType;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;
import dragonshoard.forestry.api.design.IDesignMaterial;
import dragonshoard.forestry.arboriculture.IWoodTyped;
import dragonshoard.forestry.core.blocks.TileEntityMetadata;
import dragonshoard.forestry.core.utils.Translator;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WoodManager {

    private static List<IPlankType> PLANK_TYPES;
    private static Map<IPlankType, ItemStack> PLANKS_STACKS;

    public static String getDisplayName(IWoodTyped wood, IWoodType woodType) {
        WoodBlockKind blockKind = wood.getBlockKind();

        String displayName;

        if (woodType instanceof EnumETLog || woodType instanceof EnumShrubLog) {
            String customUnlocalizedName =
                    "tile.et." + blockKind + "." + woodType + ".name";

            if (Translator.canTranslateToLocal(customUnlocalizedName)) {
                displayName = Translator.translateToLocal(customUnlocalizedName);
            } else {
                String woodGrammar =
                        Translator.translateToLocal("for." + blockKind + ".grammar");
                String woodTypeName =
                        Translator.translateToLocal("et.trees.woodType." + woodType);

                displayName = woodGrammar.replace("%TYPE", woodTypeName);
            }
        } else {
            throw new IllegalArgumentException("Unknown wood type: " + woodType);
        }

        if (wood.isFireproof()) {
            displayName = Translator.translateToLocalFormatted(
                    "tile.for.fireproof",
                    displayName
            );
        }

        return displayName;
    }

    public static IPlankType getPlankType(int index) {
        IDesignMaterial wood =
                CarpentryManager.carpentryInterface.getWoodMaterial(index);

        if (wood instanceof IPlankType plankType) {
            return plankType;
        }

        return ExtraTreePlanks.Fir;
    }

    public static int getPlankTypeIndex(IPlankType type) {
        int index =
                CarpentryManager.carpentryInterface.getCarpentryWoodIndex(type);

        return Math.max(index, 0);
    }

    @Nullable
    public static FenceType getFenceType(ItemStack stack) {
        FenceDescription description = getFenceDescription(stack);

        return description == null ? null : description.getFenceType();
    }

    @Nullable
    public static FenceDescription getFenceDescription(ItemStack stack) {
        if (ModuleWood.blockMultiFence != null
                && stack.is(ModuleWood.blockMultiFence.asItem())) {

            int damage = TileEntityMetadata.getItemDamage(stack);
            return getFenceDescription(damage);
        }

        // Legacy support for the original wood fence recipes was removed.
        return null;
    }

    public static FenceDescription getFenceDescription(int meta) {
        return new FenceDescription(meta);
    }

    public static FenceType getFenceType(int meta) {
        return getFenceDescription(meta).getFenceType();
    }

    public static ItemStack getGate(IPlankType plank) {
        if (plank == VanillaPlanks.OAK) {
            return new ItemStack(Blocks.OAK_FENCE_GATE);
        }

        return TreeManager.woodAccess.getStack(
                plank.getWoodType(),
                WoodBlockKind.FENCE_GATE,
                false
        );
    }

    public static ItemStack getDoor(IPlankType plank) {
        if (plank == VanillaPlanks.OAK) {
            return new ItemStack(Items.OAK_DOOR);
        } else if (plank == VanillaPlanks.BIRCH) {
            return new ItemStack(Items.BIRCH_DOOR);
        } else if (plank == VanillaPlanks.SPRUCE) {
            return new ItemStack(Items.SPRUCE_DOOR);
        } else if (plank == VanillaPlanks.BIG_OAK) {
            return new ItemStack(Items.DARK_OAK_DOOR);
        } else if (plank == VanillaPlanks.JUNGLE) {
            return new ItemStack(Items.JUNGLE_DOOR);
        } else if (plank == VanillaPlanks.ACACIA) {
            return new ItemStack(Items.ACACIA_DOOR);
        }

        return TreeManager.woodAccess.getStack(
                plank.getWoodType(),
                WoodBlockKind.DOOR,
                false
        );
    }

    public static ItemStack getFence(
            IPlankType plank,
            FenceType type,
            int amount
    ) {
        return getFence(plank, plank, type, amount);
    }

    public static ItemStack getFence(
            IPlankType plank,
            IPlankType plank2,
            FenceType type,
            int amount
    ) {
        int ordinal = type.ordinal();
        int metadata = getPlankTypeIndex(plank) + 256 * ordinal;

        ItemStack stack = TileEntityMetadata.getItemStack(
                ModuleWood.blockMultiFence,
                metadata + 65536 * getPlankTypeIndex(plank2)
        );

        stack.setCount(amount);
        return stack;
    }

    public static List<IPlankType> getAllPlankTypes() {
        if (PLANK_TYPES == null) {
            PLANK_TYPES = new ArrayList<>();

            Collections.addAll(PLANK_TYPES, ExtraTreePlanks.VALUES);
            Collections.addAll(PLANK_TYPES, ForestryPlanks.values());
            Collections.addAll(PLANK_TYPES, VanillaPlanks.values());
        }

        return PLANK_TYPES;
    }

    public static Map<IPlankType, ItemStack> getAllPlankStacks() {
        if (PLANKS_STACKS == null) {
            PLANKS_STACKS = new HashMap<>();

            for (IPlankType type : getAllPlankTypes()) {
                PLANKS_STACKS.put(type, type.getStack(false));
            }
        }

        return PLANKS_STACKS;
    }

    public static Collection<ItemStack> getAllPlankStacks(IPlankType type) {
        Map<IPlankType, ItemStack> planks =
                new HashMap<>(getAllPlankStacks());

        planks.remove(type);
        return planks.values();
    }

    @Nullable
    public static IPlankType getPlankType(ItemStack itemStack) {
        for (IPlankType type : getAllPlankTypes()) {
            if (ItemStack.isSameItem(type.getStack(false), itemStack)) {
                return type;
            }
        }

        return null;
    }
}
