package dragonshoard.forestry.core.items;

import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.forestry.core.gui.BinnieCoreGUI;
import dragonshoard.forestry.api.core.IModelManager;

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

import java.util.List;

public class ItemFieldKit extends ItemCore {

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

        if (!player.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND) {
            BinnieCore.getBinnieProxy().openGui(
                    BinnieCoreGUI.FIELD_KIT,
                    player,
                    player.blockPosition()
            );
        }

        return InteractionResultHolder.pass(stack);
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
            tooltip.add(Component.literal("No paper"));
        } else {
            tooltip.add(Component.literal(
                    remaining + " sheet" + (remaining > 1 ? "s" : "") + " of paper"
            ));
        }

        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal("Field Kit");
    }
}