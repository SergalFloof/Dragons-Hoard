package dragonshoard.forestry.core.items;

import dragonshoard.forestry.api.core.gui.IGuiItem;
import dragonshoard.forestry.core.gui.GuiHandler;
import dragonshoard.forestry.core.gui.IGuiHandlerItem;
import dragonshoard.forestry.core.gui.genesis.WindowGenesis;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.registration.MenuRegistry;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public class ItemGenesis extends ItemCore implements IGuiHandlerItem {

    public ItemGenesis() {
        super("genesis");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            GuiHandler.openGui(player, this, 0);
        }

        return InteractionResultHolder.sidedSuccess(
                stack,
                level.isClientSide
        );
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    @Nullable
    public Screen getGui(Player player, ItemStack heldItem, int data) {
        // The registered MenuType supplies the Genesis screen.
        return null;
    }

    @Override
    @Nullable
    public AbstractContainerMenu getContainer(
            Player player,
            ItemStack heldItem,
            int data
    ) {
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

        WindowGenesis window = Window.createWithMenu(
                MenuRegistry.GENESIS.get(),
                containerId,
                () -> new WindowGenesis(
                        player,
                        null,
                        Dist.DEDICATED_SERVER
                )
        );

        window.initialiseServer();

        return window.getContainer();
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal("Genesis");
    }
}