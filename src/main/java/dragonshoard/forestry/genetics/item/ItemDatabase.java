
package dragonshoard.forestry.genetics.item;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.gui.IGuiItem;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.genetics.Genetics;
import dragonshoard.forestry.genetics.core.GeneticsGUI;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemDatabase extends Item implements IGuiItem, IItemModelRegister {

    public ItemDatabase() {
        super(new Item.Properties().stacksTo(1));
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
    	manager.registerItemModel(
    	        item,
    	        0,
    	        Constants.GENETICS_MOD_ID,
    	        "geneticdatabase"
    	);

    	manager.registerItemModel(
    	        item,
    	        1,
    	        Constants.GENETICS_MOD_ID,
    	        "geneticdatabase_master"
    	);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            net.minecraft.world.InteractionHand hand
    ) {
        ItemStack itemStack = player.getItemInHand(hand);
        openGuiOnRightClick(itemStack, level, player);

        return InteractionResultHolder.pass(itemStack);
    }

    @Override
    public Component getName(ItemStack itemStack) {
        return Component.translatable(
                isMaster(itemStack)
                        ? "genetics.item.database.master.name"
                        : "genetics.item.database.name"
        );
    }

    protected boolean isMaster(ItemStack itemStack) {
        return itemStack.getDamageValue() > 0;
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

        GeneticsGUI id = isMaster(itemStack)
                ? GeneticsGUI.DATABASE_MASTER
                : GeneticsGUI.DATABASE;

        Genetics.proxy.openGui(id, player, player.blockPosition());
    }
}
