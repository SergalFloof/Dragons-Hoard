
package dragonshoard.arboretum.genetics.machine.craftgui;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;

public class WindowGeneBankMaster extends WindowGeneBank {

    public WindowGeneBankMaster(
            final Player player,
            final Container inventory,
            final Dist side
    ) {
        super(player, inventory, side, true);
    }
}
