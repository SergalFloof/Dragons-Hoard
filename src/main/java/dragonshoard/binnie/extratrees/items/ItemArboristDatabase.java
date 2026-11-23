
package dragonshoard.binnie.extratrees.items;

import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.gui.ExtraTreesGUID;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.Tabs;
import dragonshoard.forestry.api.core.gui.IGuiItem;

import net.minecraft.ChatFormatting;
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

public class ItemArboristDatabase extends Item implements IItemModelRegister, IGuiItem {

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
            Level level,
            List<Component> tooltip,
            net.minecraft.world.item.TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        if (isMaster(stack)) {
            tooltip.add(
                    Component.translatable(
                            "extratrees.item.database.arborist.master.tooltip"
                    ).withStyle(ChatFormatting.DARK_PURPLE)
            );
        }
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

        ExtraTreesGUID id = isMaster(itemStack)
                ? ExtraTreesGUID.DATABASE_MASTER
                : ExtraTreesGUID.DATABASE;

        ExtraTrees.proxy.openGui(
                id,
                player,
                player.blockPosition()
        );
    }

    @Override
    public Component getName(ItemStack itemStack) {
        return Component.translatable(
                "extratrees.item.database.arborist."
                        + (isMaster(itemStack) ? "master.name" : "name")
        );
    }

    protected boolean isMaster(ItemStack itemStack) {
        return itemStack.getDamageValue() > 0;
    }
}
