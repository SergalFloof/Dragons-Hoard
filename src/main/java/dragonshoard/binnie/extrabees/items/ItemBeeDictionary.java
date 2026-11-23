
package dragonshoard.binnie.extrabees.items;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.gui.IGuiItem;
import dragonshoard.binnie.extrabees.ExtraBees;
import dragonshoard.binnie.extrabees.gui.ExtraBeesGUID;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

public class ItemBeeDictionary extends Item implements IItemModelRegister, IGuiItem {

    public ItemBeeDictionary() {
        super(new Item.Properties().stacksTo(1));
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0);
        manager.registerItemModel(item, 1, "dictionary_master");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack itemStack = player.getItemInHand(hand);
        openGuiOnRightClick(itemStack, level, player);

        return InteractionResultHolder.sidedSuccess(
                itemStack,
                level.isClientSide
        );
    }

    @Override
    public void openGuiOnRightClick(
            ItemStack itemStack,
            Level world,
            Player player
    ) {
        if (world.isClientSide) {
            return;
        }

        ExtraBeesGUID id = itemStack.getDamageValue() == 0
                ? ExtraBeesGUID.DATABASE
                : ExtraBeesGUID.DATABASE_MASTER;

        ExtraBees.proxy.openGui(
                id,
                player,
                player.blockPosition()
        );
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(
                stack.getDamageValue() == 0
                        ? "Apiarist Database"
                        : "Master Apiarist Database"
        );
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Level level,
            List<Component> tooltip,
            net.minecraft.world.item.TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        if (stack.getDamageValue() > 0) {
            tooltip.add(Component.literal("Flora-in-a-box"));
        }
    }
}
