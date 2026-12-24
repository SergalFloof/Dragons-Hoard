package dragonshoard.core.statements;

import java.util.Locale;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

import dragonshoard.api.inventory.IItemHandlerFiltered;
import dragonshoard.api.items.IList;
import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.ITriggerExternal;
import dragonshoard.api.statements.StatementParameterItemStack;
import dragonshoard.core.client.BCCoreSprites;
import dragonshoard.core.client.sprite.SpriteHolderRegistry.SpriteHolder;
import dragonshoard.core.util.LocaleUtil;


public class TriggerInventoryLevel extends BCStatement implements ITriggerExternal {

    public final TriggerType type;

    public TriggerInventoryLevel(TriggerType type) {
        super(
            "buildcraft:inventorylevel." + type.name().toLowerCase(Locale.ROOT),
            "buildcraft.inventorylevel." + type.name().toLowerCase(Locale.ROOT),
            "buildcraft.filteredBuffer." + type.name().toLowerCase(Locale.ROOT)
        );
        this.type = type;
    }

    @Override
    public int maxParameters() {
        return 1;
    }

    @Override
    public SpriteHolder getSprite() {
        return BCCoreSprites.TRIGGER_INVENTORY_LEVEL.get(type);
    }

    @Override
    public String getDescription() {
        return String.format(
            Locale.ROOT,
            LocaleUtil.localize("gate.trigger.inventorylevel.below"),
            (int) (type.level * 100)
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

        Direction capabilitySide = side == null ? null : side.getOpposite();

        IItemHandler itemHandler = tile.getCapability(
            ForgeCapabilities.ITEM_HANDLER,
            capabilitySide
        ).resolve().orElse(null);

        if (itemHandler == null) {
            return false;
        }

        IItemHandlerFiltered filters = itemHandler instanceof IItemHandlerFiltered filtered
            ? filtered
            : null;

        StatementParameterItemStack param = getParam(
            0,
            parameters,
            new StatementParameterItemStack()
        );

        ItemStack searchStack = param.getItemStack();

        int itemSpace = 0;
        int foundItems = 0;

        for (int slot = 0; slot < itemHandler.getSlots(); slot++) {
            ItemStack stackInSlot = itemHandler.getStackInSlot(slot);

            if (stackInSlot.isEmpty()) {
                if (searchStack.isEmpty()) {
                    itemSpace += itemHandler.getSlotLimit(slot);
                } else if (searchStack.getItem() instanceof IList) {
                    // Lists require a filtered inventory to determine compatibility.
                    ItemStack filter = filters == null
                        ? ItemStack.EMPTY
                        : filters.getFilter(slot);

                    if (matchesStackOrList(searchStack, filter)) {
                        itemSpace += Math.min(
                            filter.getMaxStackSize(),
                            itemHandler.getSlotLimit(slot)
                        );
                    }
                } else {
                    ItemStack stack = searchStack.copy();

                    int count = Math.min(
                        itemHandler.getSlotLimit(slot),
                        searchStack.getMaxStackSize()
                    );

                    stack.setCount(count);

                    ItemStack leftover = itemHandler.insertItem(slot, stack, true);

                    itemSpace += leftover.isEmpty()
                        ? count
                        : count - leftover.getCount();
                }
            } else {
                if (searchStack.isEmpty() || matchesStackOrList(searchStack, stackInSlot)) {
                    itemSpace += Math.min(
                        stackInSlot.getMaxStackSize(),
                        itemHandler.getSlotLimit(slot)
                    );

                    foundItems += stackInSlot.getCount();
                }
            }
        }

        if (itemSpace > 0) {
            float percentage = foundItems / (float) itemSpace;
            return percentage < type.level;
        }

        return false;
    }

    private static boolean matchesStackOrList(ItemStack search, ItemStack target) {
        if (search.isEmpty() || target.isEmpty()) {
            return false;
        }

        if (search.getItem() instanceof IList list) {
            return list.matches(search, target);
        }

        if (target.getItem() instanceof IList list) {
            return list.matches(target, search);
        }

        return ItemStack.isSameItemSameTags(search, target);
    }

    @Override
    public IStatementParameter createParameter(int index) {
        return new StatementParameterItemStack();
    }

    @Override
    public IStatement[] getPossible() {
        return BCCoreStatements.TRIGGER_INVENTORY_ALL;
    }

    public enum TriggerType {
        BELOW25(0.25F),
        BELOW50(0.5F),
        BELOW75(0.75F);

        public static final TriggerType[] VALUES = values();

        public final float level;

        TriggerType(float level) {
            this.level = level;
        }
    }
}