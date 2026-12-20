
package dragonshoard.arboretum.database;

import java.util.List;
import java.util.regex.Pattern;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class DatabaseFilterToolTip extends DatabaseFilter {

    public DatabaseFilterToolTip(Pattern pattern) {
        super(pattern);
    }

    @Override
    public boolean test(ItemStack itemStack) {
        List<Component> lines = itemStack.getTooltipLines(
                Minecraft.getInstance().player,
                TooltipFlag.NORMAL
        );

        // The first line is the item's display name, not its description.
        if (lines.size() <= 1) {
            return false;
        }

        return lines.subList(1, lines.size()).stream()
                .map(Component::getString)
                .anyMatch(line -> pattern.matcher(line).find());
    }
}
