
package dragonshoard.binnie.extratrees.items;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.design.IToolHammer;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemSetSquare extends Item implements IToolHammer, IItemModelRegister {

    private final EnumSetSquareMode mode;

    public ItemSetSquare(final EnumSetSquareMode mode) {
        super(new Item.Properties().stacksTo(1));

        this.mode = mode;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(
                item,
                0,
                "setSquare" + this.mode.ordinal()
        );
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal("Set Square");
    }

    @Override
    public boolean isActive(final ItemStack item) {
        return this.mode == EnumSetSquareMode.Rotate;
    }

    @Override
    public void onHammerUsed(final ItemStack item, final Player player) {
        // The set square does not consume durability.
    }

    public enum EnumSetSquareMode {
        Rotate,
        Edit,
        Swap
    }
}
