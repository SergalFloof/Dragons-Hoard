package dragonshoard.api.statements;

import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.api.core.IConvertable;
import dragonshoard.api.core.render.ISprite;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IGuiSlot extends IConvertable {

    String getUniqueTag();

    @OnlyIn(Dist.CLIENT)
    String getDescription();

    @OnlyIn(Dist.CLIENT)
    default List<String> getTooltip() {
        String description = getDescription();

        if (description == null) {
            return List.of();
        }

        return List.of(description);
    }

    @OnlyIn(Dist.CLIENT)
    @Nullable
    ISprite getSprite();
}