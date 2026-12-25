
package dragonshoard.misc.pipes.stripes;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.api.pipes.IStripesActivator;
import dragonshoard.api.pipes.IStripesHandlerItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockSourceImpl;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

public enum StripesHandlerDispenser implements IStripesHandlerItem {
    INSTANCE;

    public static final List<Item> ITEMS = new ArrayList<>();
    public static final List<Class<? extends Item>> ITEM_CLASSES =
            new ArrayList<>();
    
    private static class DispenserAccess extends DispenserBlock {
        private DispenserAccess() {
            super(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
        }

        public DispenseItemBehavior getBehavior(ItemStack stack) {
            return getDispenseMethod(stack);
        }
    }

    private static final DispenserAccess DISPENSER_ACCESS =
            new DispenserAccess();

    private static boolean shouldHandle(ItemStack stack) {
        if (ITEMS.contains(stack.getItem())) {
            return true;
        }

        Class<?> itemClass = stack.getItem().getClass();

        while (itemClass != Item.class && itemClass != null) {
            if (ITEM_CLASSES.contains(itemClass)) {
                return true;
            }

            itemClass = itemClass.getSuperclass();
        }

        return false;
    }

    @Override
    public boolean handle(
            Level level,
            BlockPos pos,
            Direction direction,
            ItemStack stack,
            Player player,
            IStripesActivator activator
    ) {
        if (stack.isEmpty()) {
            return false;
        }

        DispenseItemBehavior behavior =
                DISPENSER_ACCESS.getBehavior(stack);

        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }

        BlockSourceImpl source = new BlockSourceImpl(serverLevel, pos);

        ItemStack output = behavior.dispense(source, stack.copy());

        player.getInventory().setItem(
                player.getInventory().selected,
                output
        );

        return true;
    }
}
