
package dragonshoard.arboretum.genetics.gui.punnett;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.resource.stylesheet.StyleSheetManager;
import dragonshoard.arboretum.genetics.Genetics;

public class WindowPunnettSquare extends Window {

    public WindowPunnettSquare(
            Player player,
            @Nullable Container inventory,
            Dist side
    ) {
        super(245, 205, player, inventory, side);
    }

    public static Window create(
            Player player,
            @Nullable Container inventory,
            Dist side
    ) {
        return new WindowPunnettSquare(player, inventory, side);
    }

    @Override
    public String getModId() {
        return Genetics.instance.getModId();
    }

    @Override
    public String getBackgroundTextureName() {
        return "Punnett";
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        setTitle("Punnett Square");
        CraftGUI.RENDER.setStyleSheet(
                StyleSheetManager.getSheet(StyleSheetManager.PUNNETT_SHEET)
        );
    }
}
