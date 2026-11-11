package dragonshoard.forestry.book.items;

import javax.annotation.Nullable;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.book.IForesterBook;
import dragonshoard.forestry.book.BookLoader;
import dragonshoard.forestry.book.gui.GuiForesterBook;
import dragonshoard.forestry.book.gui.GuiForestryBookCategories;
import dragonshoard.forestry.core.items.ItemWithGui;

public class ItemForesterBook extends ItemWithGui {

    @OnlyIn(Dist.CLIENT)
    @Override
    public Screen getGui(Player player, ItemStack heldItem, int data) {
        IForesterBook book = BookLoader.INSTANCE.loadBook();

        GuiForesterBook guiScreen = GuiForesterBook.getGuiScreen();

        if (guiScreen != null && guiScreen.getBook() != book) {
            GuiForesterBook.setGuiScreen(null);
            guiScreen = null;
        }

        return guiScreen != null
                ? guiScreen
                : new GuiForestryBookCategories(book);
    }

    @Nullable
    @Override
    public AbstractContainerMenu getContainer(Player player, ItemStack heldItem, int data) {
        return null;
    }
}