
package dragonshoard.arboretum.arboriculture.items;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.IItemModelRegister;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.arboriculture.gui.database.WindowArboristDatabase;
import dragonshoard.arboretum.core.gui.GuiHandler;
import dragonshoard.arboretum.core.gui.IGuiHandlerItem;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.registration.MenuRegistry;

import java.util.List;

public class ItemArboristDatabase extends Item
        implements IItemModelRegister, IGuiHandlerItem {

    public ItemArboristDatabase() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0, "arborist_database");
        manager.registerItemModel(item, 1, "master_arborist_database");
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            net.minecraft.world.item.TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        if (isMaster(stack)) {
            tooltip.add(
                    Component.translatable(
                            "dragonshoard.arboretum.item.database.arborist.master.tooltip"
                    )
            );
        }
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

        WindowArboristDatabase window = Window.createWithMenu(
                MenuRegistry.ARBORIST_DATABASE.get(),
                containerId,
                () -> new WindowArboristDatabase(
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
        return Component.translatable(
                "dragonshoard.arboretum.item.database.arborist."
                        + (isMaster(stack) ? "master.name" : "name")
        );
    }

    protected boolean isMaster(ItemStack stack) {
        return stack.getDamageValue() > 0;
    }
}
