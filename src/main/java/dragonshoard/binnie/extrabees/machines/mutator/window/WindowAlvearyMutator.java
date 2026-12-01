
package dragonshoard.binnie.extrabees.machines.mutator.window;

import java.text.NumberFormat;

import javax.annotation.Nullable;

import org.apache.commons.lang3.tuple.Pair;

import dragonshoard.forestry.apiculture.inventory.AlvearyMutationHandler;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.minecraft.control.ControlItemDisplay;
import dragonshoard.forestry.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlot;
import dragonshoard.forestry.core.machines.Machine;

import net.minecraft.ChatFormatting;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;

public class WindowAlvearyMutator extends Window {

    public WindowAlvearyMutator(
            final Player player,
            final Container inventory,
            final Dist side
    ) {
        super(176, 176, player, inventory, side);
    }

    @Nullable
    public static Window create(
            final Player player,
            @Nullable final Container inventory,
            final Dist side
    ) {
        if (inventory == null) {
            return null;
        }

        return new WindowAlvearyMutator(player, inventory, side);
    }

    @Override
    public void initialiseClient() {
        this.setTitle(
                Machine.getMachine(this.getInventory())
                        .getPackage()
                        .getDisplayName()
        );

        new ControlPlayerInventory(this);

        new ControlSlot.Builder(this, 79, 30).assign(0);

        new ControlText(
                this,
                new Area(0, 52, getWidth(), 16),
                "Possible Mutagens:",
                TextJustification.MIDDLE_CENTER
        ).setColor(5592405);

        final int size = AlvearyMutationHandler.getMutagens().size();
        final int width = size * 18;

        NumberFormat numberFormat = NumberFormat.getNumberInstance();

        if (size > 0) {
            int x = (getWidth() - width) / 2;

            for (final Pair<ItemStack, Float> mutagen
                    : AlvearyMutationHandler.getMutagens()) {

                final ControlItemDisplay display =
                        new ControlItemDisplay(this, x, 66);

                display.setItemStack(mutagen.getKey());
                display.setTooltip();

                Float multiplier = mutagen.getValue();
                String format = numberFormat.format(multiplier);

                display.addTooltip(
                        ChatFormatting.GRAY
                                + "Multiplier: "
                                + format
                                + "x"
                );

                x += 18;
            }
        }
    }

    @Override
    protected String getModId() {
        return Constants.EXTRA_BEES_MOD_ID;
    }

    @Override
    public String getBackgroundTextureName() {
        return "AlvearyMutator";
    }
}
