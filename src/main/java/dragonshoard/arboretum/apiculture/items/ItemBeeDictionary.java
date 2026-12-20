
package dragonshoard.arboretum.apiculture.items;

import java.util.List;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.IItemModelRegister;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.apiculture.genetics.gui.database.WindowApiaristDatabase;
import dragonshoard.arboretum.core.gui.GuiHandler;
import dragonshoard.arboretum.core.gui.IGuiHandlerItem;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.registration.ItemRegistration;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemBeeDictionary extends Item
        implements IGuiHandlerItem, IItemModelRegister {

    public ItemBeeDictionary() {
        super(new Item.Properties().stacksTo(1));
    }

    public static ItemStack createStack(boolean master) {
        ItemStack stack = new ItemStack(
                ItemRegistration.BEE_DICTIONARY.get()
        );

        if (master) {
            stack.setDamageValue(1);
            stack.getOrCreateTag().putInt("CustomModelData", 1);
        }

        return stack;
    }

    public static boolean isMaster(ItemStack stack) {
        return stack.getDamageValue() > 0;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
        // Modern item model registration selects one base model per item.
        // The master database variant is selected by CustomModelData in the
        // bee_dictionary item model's override list.
        manager.registerItemModel(item, 0, "bee_dictionary");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            GuiHandler.openGui(player, this, isMaster(stack) ? 1 : 0);
        }

        return InteractionResultHolder.sidedSuccess(
                stack,
                level.isClientSide
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    @Nullable
    public Screen getGui(Player player, ItemStack heldItem, int data) {
        return null;
    }

    @Override
    @Nullable
    public AbstractContainerMenu getContainer(Player player, ItemStack heldItem, int data) {
        return getContainer(0, player, heldItem, data);
    }

    @Override
    @Nullable
    public AbstractContainerMenu getContainer(
            int containerId,
            Player player,
            ItemStack heldItem,
            int data
    ) {
        if (heldItem.getItem() != this) {
            return null;
        }

        Window window = Window.createWithMenu(
                MenuRegistry.APIARIST_DATABASE.get(),
                containerId,
                () -> new WindowApiaristDatabase(
                        player,
                        Dist.DEDICATED_SERVER,
                        data > 0
                )
        );
        window.initialiseServer();
        return window.getContainer();
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(
                isMaster(stack)
                        ? "Master Apiarist Database"
                        : "Apiarist Database"
        );
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        if (isMaster(stack)) {
            tooltip.add(Component.literal("Flora-in-a-box"));
        }
    }
}
