package dragonshoard.arboretum.botany.items;


import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import javax.annotation.Nullable;

import dragonshoard.arboretum.botany.gui.database.WindowBotanistDatabase;
import dragonshoard.arboretum.botany.modules.ModuleDatabase;
import dragonshoard.arboretum.core.gui.GuiHandler;
import dragonshoard.arboretum.core.gui.IGuiHandlerItem;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemDatabaseBotany extends ItemBotany implements IGuiHandlerItem {

    private static final String MASTER_TAG = "Master";

    public ItemDatabaseBotany() {
        super("botany_database");
    }

    public static ItemStack createStack(boolean master) {
        ItemStack stack = new ItemStack(
                ModuleDatabase.database
        );

        if (master) {
            stack.getOrCreateTag().putBoolean(MASTER_TAG, true);
        }

        return stack;
    }

    public static boolean isMaster(ItemStack stack) {
        return stack.hasTag()
                && stack.getTag().getBoolean(MASTER_TAG);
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
    public AbstractContainerMenu getContainer(int containerId, Player player, ItemStack heldItem, int data) {
        if (heldItem.getItem() != this) return null;
        Window window = Window.createWithMenu(
                MenuRegistry.BOTANY_DATABASE.get(),
                containerId,
                () -> new WindowBotanistDatabase(player, Dist.DEDICATED_SERVER, data > 0)
        );
        window.initialiseServer();
        return window.getContainer();
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(
                isMaster(stack)
                        ? "item.botany.database.master.name"
                        : "item.botany.database.name"
        );
    }
}