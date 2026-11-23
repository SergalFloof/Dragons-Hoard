
package dragonshoard.binnie.extratrees.gui;

import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.forestry.core.gui.minecraft.Window;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;

import javax.annotation.Nullable;

public class WindowSetSquare extends Window {

    public WindowSetSquare(
            Player player,
            @Nullable Container inventory,
            Dist side
    ) {
        super(150, 150, player, inventory, side);
    }

    public static Window create(
            Player player,
            Level world,
            int x,
            int y,
            int z,
            Dist side
    ) {
        return new WindowSetSquare(player, null, side);
    }

    @Override
    protected String getModId() {
        return ExtraTrees.instance.getModId();
    }

    @Override
    protected String getBackgroundTextureName() {
        // TODO: Add a background texture.
        return null;
    }

    @Override
    public void initialiseClient() {
    }
}
