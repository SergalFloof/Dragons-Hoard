package forestry.sorting.tiles;

import javax.annotation.Nullable;

import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;

import forestry.api.core.ILocatable;
import forestry.api.genetics.IFilterLogic;
import forestry.core.tiles.ITitled;

public interface IFilterContainer extends ILocatable, ITitled {

    @Nullable
    Container getBuffer();

    BlockEntity getTileEntity();

    IFilterLogic getLogic();
}