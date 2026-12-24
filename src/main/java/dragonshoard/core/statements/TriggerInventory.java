package dragonshoard.core.statements;

import java.util.Locale;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

import dragonshoard.api.items.IList;
import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.ITriggerExternal;
import dragonshoard.api.statements.StatementParameterItemStack;
import dragonshoard.core.client.BCCoreSprites;
import dragonshoard.core.client.sprite.SpriteHolderRegistry.SpriteHolder;
import dragonshoard.core.util.LocaleUtil;



public class TriggerInventory extends BCStatement implements ITriggerExternal {

    public final State state;

    public TriggerInventory(State state) {
        super(
            "buildcraft:inventory." + state.name().toLowerCase(Locale.ROOT),
            "buildcraft.inventory." + state.name().toLowerCase(Locale.ROOT)
        );
        this.state = state;
    }

    @Override
    public SpriteHolder getSprite() {
        return BCCoreSprites.TRIGGER_INVENTORY.get(state);
    }

    @Override
    public int maxParameters() {
        return state == State.CONTAINS || state == State.SPACE ? 1 : 0;
    }

    @Override
    public String getDescription() {
        return LocaleUtil.localize(
            "gate.trigger.inventory." + state.name().toLowerCase(Locale.ROOT)
        );
    }

    @Override
    public boolean isTriggerActive(
        BlockEntity tile,
        Direction side,
        IStatementContainer container,
        IStatementParameter[] parameters
    ) {
        if (tile == null) {
            return false;
        }

        ItemStack searchedStack = ItemStack.EMPTY;

        if (parameters != null
            && parameters.length >= 1
            && parameters[0] != null) {
            searchedStack = parameters[0].getItemStack();
        }

        Direction capabilitySide = side == null ? null : side.getOpposite();

        IItemHandler handler = tile.getCapability(
            ForgeCapabilities.ITEM_HANDLER,
            capabilitySide
        ).resolve().orElse(null);

        if (handler == null) {
            return false;
        }

        boolean hasSlots = false;
        boolean foundItems = false;
        boolean foundSpace = false;

        for (int i = 0; i < handler.getSlots(); i++) {
            hasSlots = true;

            ItemStack stack = handler.getStackInSlot(i);

            boolean stackMatches = !stack.isEmpty()
                && (searchedStack.isEmpty() || stacksOrListsMerge(stack, searchedStack));

            foundItems |= stackMatches;

            boolean slotCanAccept = stack.isEmpty()
                || (stacksOrListsMerge(stack, searchedStack)
                    && stack.getCount() < stack.getMaxStackSize());

            boolean insertionPossible = searchedStack.isEmpty()
                || searchedStack.getItem() instanceof IList
                || handler.insertItem(i, searchedStack, true).isEmpty();

            foundSpace |= slotCanAccept && insertionPossible;
        }

        if (!hasSlots) {
            return false;
        }

        return switch (state) {
            case EMPTY -> !foundItems;
            case CONTAINS -> foundItems;
            case SPACE -> foundSpace;
            case FULL -> !foundSpace;
        };
    }

    private static boolean stacksOrListsMerge(ItemStack first, ItemStack second) {
        if (first.isEmpty() || second.isEmpty()) {
            return false;
        }

        if (first.getItem() instanceof IList || second.getItem() instanceof IList) {
            return first.getItem() == second.getItem();
        }

        return ItemStack.isSameItemSameTags(first, second);
    }

    @Override
    public IStatementParameter createParameter(int index) {
        return new StatementParameterItemStack();
    }

    @Override
    public IStatement[] getPossible() {
        return BCCoreStatements.TRIGGER_INVENTORY_ALL;
    }

    public enum State {
        EMPTY,
        CONTAINS,
        SPACE,
        FULL;

        public static final State[] VALUES = values();
    }
}