package dragonshoard.arboretum.sorting.tiles;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.ILocatable;
import dragonshoard.arboretum.api.genetics.IFilterLogic;
import dragonshoard.arboretum.core.tiles.ITitled;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface IFilterContainer extends ILocatable, ITitled {

    @Nullable
    Container getBuffer();

    BlockEntity getTileEntity();

    IFilterLogic getLogic();
}