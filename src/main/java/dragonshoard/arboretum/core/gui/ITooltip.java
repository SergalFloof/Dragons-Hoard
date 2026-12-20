package dragonshoard.arboretum.core.gui;

import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface ITooltip {

    @OnlyIn(Dist.CLIENT)
    void getTooltip(Tooltip tooltip, TooltipFlag tooltipFlag);
}