package dragonshoard.forestry.core.blocks;

import net.minecraft.util.StringRepresentable;

public interface IBlockType extends StringRepresentable {

    IMachineProperties<?> getMachineProperties();
}