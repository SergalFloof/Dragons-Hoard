
package dragonshoard.arboretum.design.items;

import dragonshoard.arboretum.api.core.IItemModelRegister;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.api.design.IToolHammer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemHammer extends Item implements IToolHammer, IItemModelRegister {

    private final boolean isDurableHammer;

    public ItemHammer(boolean durable) {
        super(new Item.Properties().durability(durable ? 1562 : 251));

        this.isDurableHammer = durable;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(
                item,
                0,
                this.isDurableHammer ? "durable_hammer" : "carpentry_hammer"
        );
    }

    @Override
    public Component getName(ItemStack itemStack) {
        return Component.translatable(
                this.isDurableHammer
                        ? "item.arboretum.durable_hammer"
                        : "item.arboretum.hammer"
        );
    }

    @Override
    public boolean isActive(ItemStack itemStack) {
        return true;
    }

    @Override
    public void onHammerUsed(ItemStack itemStack, Player player) {
        EquipmentSlot slot = player.getMainHandItem() == itemStack
                ? EquipmentSlot.MAINHAND
                : EquipmentSlot.OFFHAND;

        itemStack.hurtAndBreak(
                1,
                player,
                entity -> entity.broadcastBreakEvent(slot)
        );
    }
}
