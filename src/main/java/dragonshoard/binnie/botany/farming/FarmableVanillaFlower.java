package dragonshoard.binnie.botany.farming;

import dragonshoard.binnie.botany.core.BotanyCore;
import dragonshoard.forestry.api.botany.genetics.IFlower;
import dragonshoard.forestry.api.botany.genetics.IFlowerRoot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FarmableVanillaFlower extends FarmableFlower {

    @Override
    public boolean isGermling(ItemStack itemStack) {
        return BotanyCore.getFlowerRoot().getConversion(itemStack) != null;
    }

    @Override
    public boolean plantSaplingAt(
        Player player,
        ItemStack germling,
        Level level,
        BlockPos pos
    ) {
        IFlowerRoot flowerRoot = BotanyCore.getFlowerRoot();
        IFlower flower = flowerRoot.getConversion(germling);

        return flower != null
            && flowerRoot.plant(level, pos, flower, player.getGameProfile());
    }
}