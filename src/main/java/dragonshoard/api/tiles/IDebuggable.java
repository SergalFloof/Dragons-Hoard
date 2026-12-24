package dragonshoard.api.tiles;

import java.util.List;

import net.minecraft.core.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IDebuggable {

    void getDebugInfo(
            List<String> left,
            List<String> right,
            Direction side
    );

    @OnlyIn(Dist.CLIENT)
    default void getClientDebugInfo(
            List<String> left,
            List<String> right,
            Direction side
    ) {
    }
}