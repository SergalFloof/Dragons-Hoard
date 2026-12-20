package dragonshoard.arboretum.core.gui;

import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface ITooltipHelp {

    @OnlyIn(Dist.CLIENT)
    void getHelpTooltip(Tooltip tooltip, TooltipFlag tooltipFlag);
}