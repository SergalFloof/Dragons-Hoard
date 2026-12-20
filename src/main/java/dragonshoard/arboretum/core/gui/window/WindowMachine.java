package dragonshoard.arboretum.core.gui.window;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.gui.minecraft.Window;

public abstract class WindowMachine extends Window {

    public WindowMachine(
            int width,
            int height,
            Player player,
            @Nullable Container inventory,
            Dist side
    ) {
        super(width, height, player, inventory, side);
    }

    public abstract String getTitle();

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        this.setTitle(this.getTitle());
    }
}