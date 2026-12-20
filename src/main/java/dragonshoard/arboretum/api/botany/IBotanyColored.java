
package dragonshoard.arboretum.api.botany;

import net.minecraft.ChatFormatting;
import net.minecraft.util.StringRepresentable;

import javax.annotation.Nullable;

public interface IBotanyColored extends StringRepresentable {

    @Nullable
    ChatFormatting getColor();
}
