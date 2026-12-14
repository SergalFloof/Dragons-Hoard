
package dragonshoard.forestry.genetics.item;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.gui.GuiHandler;
import dragonshoard.forestry.core.gui.IGuiHandlerItem;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.genetics.machine.craftgui.WindowGeneBank;
import dragonshoard.forestry.genetics.machine.craftgui.WindowGeneBankMaster;
import dragonshoard.forestry.registration.MenuRegistry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.api.distmarker.Dist;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.genetics.Genetics;
import dragonshoard.forestry.genetics.core.GeneticsGUI;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemDatabase extends Item implements IGuiHandlerItem, IItemModelRegister {

    public ItemDatabase() {
        super(new Item.Properties().stacksTo(1));
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
        // One root model selects the standard or Master database icon
        // through the forestry:master item property.
        manager.registerItemModel(
                item,
                0,
                Constants.ASSETS,
                "genetics_database"
        );
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            net.minecraft.world.InteractionHand hand
    ) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            GuiHandler.openGui(player, this, isMaster(itemStack) ? 1 : 0);
        }
        return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide);
    }

    @Override
    public Component getName(ItemStack itemStack) {
        return Component.translatable(
                isMaster(itemStack)
                        ? "genetics.item.database.master.name"
                        : "genetics.item.database.name"
        );
    }

    protected boolean isMaster(ItemStack itemStack) {
        return itemStack.getDamageValue() > 0;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public Screen getGui(Player player, ItemStack heldItem, int data) {
        return null;
    }

    @Override
    public AbstractContainerMenu getContainer(Player player, ItemStack heldItem, int data) {
        return getContainer(0, player, heldItem, data);
    }

    @Override
    public AbstractContainerMenu getContainer(int containerId, Player player, ItemStack heldItem, int data) {
        if (heldItem.getItem() != this) return null;
        Window window = Window.createWithMenu(
                MenuRegistry.GENETICS_DATABASE.get(),
                containerId,
                () -> data > 0
                        ? new WindowGeneBankMaster(player, null, Dist.DEDICATED_SERVER)
                        : new WindowGeneBank(player, null, Dist.DEDICATED_SERVER)
        );
        window.initialiseServer();
        return window.getContainer();
    }
}
