package dragonshoard.forestry.core.items;

import dragonshoard.binnie.core.BinnieCore;

import dragonshoard.forestry.core.gui.BinnieCoreGUI;
import dragonshoard.forestry.api.core.gui.IGuiItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemGenesis extends ItemCore implements IGuiItem {

    public ItemGenesis() {
        super("genesis");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack itemStack = player.getItemInHand(hand);
        openGuiOnRightClick(itemStack, level, player);

        return InteractionResultHolder.success(itemStack);
    }

    @Override
    public void openGuiOnRightClick(ItemStack itemStack, Level world, Player player) {
        BinnieCore.getBinnieProxy().openGui(
                BinnieCoreGUI.GENESIS,
                player,
                player.blockPosition()
        );
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal("Genesis");
    }
}