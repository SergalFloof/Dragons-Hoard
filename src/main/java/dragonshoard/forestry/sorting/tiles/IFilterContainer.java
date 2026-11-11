package dragonshoard.forestry.sorting.tiles;

import javax.annotation.Nullable;

import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;

import dragonshoard.forestry.api.core.ILocatable;
import dragonshoard.forestry.api.genetics.IFilterLogic;
import dragonshoard.forestry.core.tiles.ITitled;

public interface IFilterContainer extends ILocatable, ITitled {

    @Nullable
    Container getBuffer();

    BlockEntity getTileEntity();

    IFilterLogic getLogic();
}