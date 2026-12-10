
package dragonshoard.forestry.apiculture.items;

import java.util.List;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.gui.IGuiItem;
import dragonshoard.forestry.genetics.Genetics;
import dragonshoard.forestry.genetics.core.GeneticsGUI;
import dragonshoard.forestry.registration.ItemRegistration;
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

public class ItemBeeDictionary extends Item
        implements IGuiItem, IItemModelRegister {

    public ItemBeeDictionary() {
        super(new Item.Properties().stacksTo(1));
    }

    public static ItemStack createStack(boolean master) {
        ItemStack stack = new ItemStack(
                ItemRegistration.BEE_DICTIONARY.get()
        );

        if (master) {
            stack.setDamageValue(1);
            stack.getOrCreateTag().putInt("CustomModelData", 1);
        }

        return stack;
    }

    public static boolean isMaster(ItemStack stack) {
        return stack.getDamageValue() > 0;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
        // Modern item model registration selects one base model per item.
        // The master database variant is selected by CustomModelData in the
        // bee_dictionary item model's override list.
        manager.registerItemModel(item, 0, "bee_dictionary");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);
        openGuiOnRightClick(stack, level, player);

        return InteractionResultHolder.sidedSuccess(
                stack,
                level.isClientSide
        );
    }

    @Override
    public void openGuiOnRightClick(
            ItemStack stack,
            Level world,
            Player player
    ) {
        if (world.isClientSide) {
            return;
        }

        GeneticsGUI gui = isMaster(stack)
                ? GeneticsGUI.APIARIST_DATABASE_MASTER
                : GeneticsGUI.APIARIST_DATABASE;

        Genetics.proxy.openGui(
                gui,
                player,
                player.blockPosition()
        );
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(
                isMaster(stack)
                        ? "Master Apiarist Database"
                        : "Apiarist Database"
        );
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        if (isMaster(stack)) {
            tooltip.add(Component.literal("Flora-in-a-box"));
        }
    }
}
