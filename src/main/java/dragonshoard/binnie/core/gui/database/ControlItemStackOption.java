
package dragonshoard.binnie.core.gui.database;

import dragonshoard.forestry.core.gui.controls.listbox.ControlList;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ControlItemStackOption
        extends dragonshoard.forestry.core.gui.controls.listbox.ControlItemStackOption {

    public ControlItemStackOption(
            final ControlList<ItemStack> controlList,
            final ItemStack option,
            final int y
    ) {
        super(controlList, option, y);
    }
}
