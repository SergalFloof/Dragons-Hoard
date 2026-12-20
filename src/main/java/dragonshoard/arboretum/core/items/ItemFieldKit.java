
package dragonshoard.arboretum.core.items;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.core.gui.GuiHandler;
import dragonshoard.arboretum.core.gui.IGuiHandlerItem;
import dragonshoard.arboretum.core.gui.fieldkit.WindowFieldKit;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.registration.MenuRegistry;

import java.util.List;

public class ItemFieldKit extends ItemCore implements IGuiHandlerItem {

    public ItemFieldKit() {
        super("field_kit");
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.isShiftKeyDown() || hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(stack);
        }

        if (!level.isClientSide) {
            GuiHandler.openGui(player, this, 0);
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
        // The Field Kit screen is supplied by the registered MenuType.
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

        WindowFieldKit window = Window.createWithMenu(
                MenuRegistry.FIELD_KIT.get(),
                containerId,
                () -> new WindowFieldKit(
                        player,
                        null,
                        Dist.DEDICATED_SERVER
                )
        );

        window.initialiseServer();

        return window.getContainer();
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(
            ItemStack stack,
            Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        int remaining = stack.getMaxDamage() - stack.getDamageValue();

        if (remaining == 0) {
            tooltip.add(Component.translatable("dragonshoard.arboretum.item.field_kit.no_paper"));
        } else {
            tooltip.add(Component.translatable(
                    remaining == 1
                            ? "dragonshoard.arboretum.item.field_kit.paper.one"
                            : "dragonshoard.arboretum.item.field_kit.paper.many",
                    remaining
            ));
        }

        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.arboretum.field_kit");
    }
}
