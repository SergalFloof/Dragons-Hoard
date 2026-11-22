package dragonshoard.forestry.core.gui.database;


import dragonshoard.forestry.core.AbstractMod;
import dragonshoard.forestry.core.gui.ITooltipHelp;
import dragonshoard.forestry.core.gui.Tooltip;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.world.item.TooltipFlag;

public class DatabaseTab implements ITooltipHelp {

    private final String modId;
    private final String unloc;

    public DatabaseTab(final AbstractMod mod, final String unloc) {
        this.modId = mod.getModId();
        this.unloc = unloc;
    }

    public DatabaseTab(final String modId, final String unloc) {
        this.modId = modId;
        this.unloc = unloc;
    }

    @Override
    public String toString() {
        return Translator.translateToLocal(
                this.modId + ".gui.database.tab." + this.unloc
        );
    }

    @Override
    public void getHelpTooltip(
            final Tooltip tooltip,
            final TooltipFlag tooltipFlag
    ) {
    	String helpKey = this.modId + ".gui.database.tab." + this.unloc + ".help";

    	if (Translator.canTranslateToLocal(helpKey)) {
    	    tooltip.add(Translator.translateToLocal(helpKey));
    	
        }
    }
}