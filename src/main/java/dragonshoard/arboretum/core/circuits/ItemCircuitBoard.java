
package dragonshoard.arboretum.core.circuits;

import java.util.List;
import java.util.Locale;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.circuits.ChipsetManager;
import dragonshoard.arboretum.api.circuits.ICircuit;
import dragonshoard.arboretum.api.circuits.ICircuitBoard;
import dragonshoard.arboretum.api.circuits.ICircuitLayout;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.core.ModuleCore;
import dragonshoard.arboretum.core.items.IColoredItem;
import dragonshoard.arboretum.core.items.ItemForestry;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class ItemCircuitBoard extends ItemForestry implements IColoredItem {

    private static final String BOARD_TYPE_TAG = "ForestryCircuitBoardType";

    public ItemCircuitBoard() {
        super(new Item.Properties().stacksTo(64));
    }

    /**
     * Creates an ItemStack containing the requested circuit-board type.
     */
    public static ItemStack createStack(EnumCircuitBoardType type, int amount) {
        ItemStack stack = new ItemStack(
        		dragonshoard.arboretum.registration.ItemRegistration.CIRCUIT_BOARDS.get(),
                amount
        );

        stack.getOrCreateTag().putString(
                BOARD_TYPE_TAG,
                type.name()
        );

        return stack;
    }

    /**
     * Reads the board type stored in the stack.
     * Unmarked or invalid stacks default to BASIC.
     */
    public static EnumCircuitBoardType getBoardType(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag()) {
            return EnumCircuitBoardType.BASIC;
        }

        CompoundTag tag = stack.getTag();

        // Simple board stacks store their type as a string. Fully assembled
        // circuit boards store it in CircuitBoard NBT as the short tag "T".
        if (tag.contains(BOARD_TYPE_TAG)) {
            try {
                return EnumCircuitBoardType.valueOf(
                        tag.getString(BOARD_TYPE_TAG)
                );
            } catch (IllegalArgumentException exception) {
                return EnumCircuitBoardType.BASIC;
            }
        }

        if (tag.contains("T")) {
            int ordinal = tag.getShort("T");
            EnumCircuitBoardType[] types = EnumCircuitBoardType.values();

            if (ordinal >= 0 && ordinal < types.length) {
                return types[ordinal];
            }
        }

        return EnumCircuitBoardType.BASIC;
    }
/*
    @Override
    public void registerModel(Item item, IModelManager manager) {
        for (int i = 0; i < EnumCircuitBoardType.values().length; i++) {
            manager.registerItemModel(item, i, "chipsets");
        }
    }
*/
    @Override
    public int getColorFromItemstack(ItemStack stack, int tintIndex) {
        EnumCircuitBoardType type = getBoardType(stack);

        if (tintIndex == 0) {
            return type.getPrimaryColor();
        }

        return type.getSecondaryColor();
    }

    @Override
    public Component getName(ItemStack stack) {
        EnumCircuitBoardType type = getBoardType(stack);

        return Component.translatable(
                "item.dragonshoard.arboretum.circuitboard."
                        + type.name().toLowerCase(Locale.ENGLISH)
        );
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag) {

        super.appendHoverText(stack, level, tooltip, flag);

        ICircuitBoard circuitBoard =
                ChipsetManager.circuitRegistry.getCircuitBoard(stack);

        if (circuitBoard != null) {
            circuitBoard.addTooltip(
                    tooltip.stream()
                            .map(Component::getString)
                            .collect(java.util.stream.Collectors.toCollection(
                                    java.util.ArrayList::new
                            ))
            );
        }
    }

    /**
     * Creates a circuit board with its layout and installed circuits.
     */
    public static ItemStack createCircuitboard(
            EnumCircuitBoardType type,
            @Nullable ICircuitLayout layout,
            ICircuit[] circuits) {

        ItemStack stack = createStack(type, 1);

        CompoundTag tag = new CompoundTag();

        new CircuitBoard(type, layout, circuits).writeToNBT(tag);

        stack.setTag(tag);

        return stack;
    }

    /**
     * Returns a stack of the requested board type.
     */
    public ItemStack get(EnumCircuitBoardType type) {
        return createStack(type, 1);
    }
}
