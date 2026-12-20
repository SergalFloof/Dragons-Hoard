package dragonshoard.arboretum.core.blocks;

import net.minecraft.util.StringRepresentable;

public interface IBlockType extends StringRepresentable {

    IMachineProperties<?> getMachineProperties();
}