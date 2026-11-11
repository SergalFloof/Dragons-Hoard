package dragonshoard.forestry.core.items;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.inventory.AbstractContainerMenu;

import dragonshoard.forestry.core.inventory.ItemInventoryAlyzer;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.core.gui.ContainerAlyzer;
import dragonshoard.forestry.core.gui.GuiAlyzer;
import dragonshoard.forestry.registration.MenuRegistry;

public class ItemAlyzer extends ItemWithGui {

    public ItemAlyzer() {
        super();
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        int charges = 0;

        if (stack.hasTag() && stack.getTag().contains("Charges")) {
            charges = stack.getTag().getInt("Charges");
        }

        String key = stack.getDescriptionId() + ".charges";
        tooltip.add(Component.literal(
                Translator.translateToLocalFormatted(key, charges)
        ).withStyle(ChatFormatting.GOLD));
    }

    @Override
    public AbstractContainerMenu getContainer(
            Player player,
            ItemStack heldItem,
            int data
    ) {
        return getContainer(0, player, heldItem, data);
    }

    @Override
    public AbstractContainerMenu getContainer(
            int containerId,
            Player player,
            ItemStack heldItem,
            int data
    ) {
        ItemInventoryAlyzer inventory =
                new ItemInventoryAlyzer(player, heldItem);

        return new ContainerAlyzer(
                MenuRegistry.PORTABLE_ANALYZER.get(),
                containerId,
                inventory,
                player
        );
    }

    @Override
    public Screen getGui(
            Player player,
            ItemStack heldItem,
            int data
    ) {
        ItemInventoryAlyzer inventory =
                new ItemInventoryAlyzer(player, heldItem);

        return new GuiAlyzer(player, inventory);
    }
}
