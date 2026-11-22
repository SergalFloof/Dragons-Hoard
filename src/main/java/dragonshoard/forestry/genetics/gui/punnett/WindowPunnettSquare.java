
package dragonshoard.forestry.genetics.gui.punnett;

import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.resource.stylesheet.StyleSheetManager;
import dragonshoard.forestry.genetics.Genetics;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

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
