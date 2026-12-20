
package dragonshoard.arboretum.genetics.item;

import dragonshoard.arboretum.api.core.IItemModelRegister;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.genetics.Genetics;
import dragonshoard.arboretum.genetics.core.GeneticsGUI;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemPunnettSquare extends Item implements IItemModelRegister {

    public ItemPunnettSquare() {
        super(new Item.Properties().stacksTo(1));
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
    	manager.registerItemModel(
    	        item,
    	        0,
    	        Constants.ASSETS,
    	        BuiltInRegistries.ITEM.getKey(item).getPath()
    	);
    }

    @Override
    public Component getName(ItemStack itemStack) {
        return Component.translatable("genetics.item.punnett_square.name");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (hand == InteractionHand.MAIN_HAND && !level.isClientSide) {
            Genetics.proxy.openGui(
                    GeneticsGUI.PUNNETT_SQUARE,
                    player,
                    player.blockPosition()
            );
        }

        return InteractionResultHolder.pass(itemStack);
    }
}
