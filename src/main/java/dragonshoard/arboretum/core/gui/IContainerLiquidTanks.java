
package dragonshoard.arboretum.core.gui;

import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;

import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IContainerLiquidTanks {

    @OnlyIn(Dist.CLIENT)
    void handlePipetteClickClient(int slot, Player player);

    void handlePipetteClick(int slot, ServerPlayer player);

    IFluidTank getTank(int slot);
}
