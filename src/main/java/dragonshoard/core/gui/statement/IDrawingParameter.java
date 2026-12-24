package dragonshoard.core.gui.statement;

import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.core.gui.ISimpleDrawable;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;



/** An {@link IStatementParameter} that provides methods to draw itself. */
public interface IDrawingParameter extends IStatementParameter {
    @SideOnly(Side.CLIENT)
    ISimpleDrawable getDrawable();
}
