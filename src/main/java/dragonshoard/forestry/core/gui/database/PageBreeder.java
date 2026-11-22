package dragonshoard.forestry.core.gui.database;

import com.mojang.authlib.GameProfile;

import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.page.ControlPage;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.ChatFormatting;

public class PageBreeder extends ControlPage<DatabaseTab> {

    private final GameProfile player;

    public PageBreeder(
            final IWidget parent,
            final GameProfile player,
            final DatabaseTab tab
    ) {
        super(
                parent,
                0,
                0,
                parent.getSize().xPos(),
                parent.getSize().yPos(),
                tab
        );

        this.player = player;
        this.onPageRefresh();
    }

    public void onPageRefresh() {
        this.deleteAllChildren();

        final IBreedingSystem system =
                ((WindowAbstractDatabase) Window.get(this))
                        .getBreedingSystem();

        new ControlTextCentered(
                this,
                8,
                ChatFormatting.UNDERLINE
                        + system.getDescriptor()
                        + ' '
                        + Translator.translateToLocal(
                                DatabaseConstants.BREEDER_KEY + ".profile"
                        )
        );

        new ControlTextCentered(
                this,
                75,
                system.getDiscoveredSpeciesCount()
                        + "/"
                        + system.getTotalSpeciesCount()
                        + ' '
                        + Translator.translateToLocal(
                                DatabaseConstants.BREEDER_KEY + ".species"
                        )
        );

        new ControlBreedingProgress(
                this,
                20,
                87,
                102,
                14,
                system,
                system.getDiscoveredSpeciesPercentage()
        );

        new ControlTextCentered(
                this,
                115,
                system.getDiscoveredBranchCount()
                        + "/"
                        + system.getTotalBranchCount()
                        + ' '
                        + Translator.translateToLocal(
                                DatabaseConstants.BREEDER_KEY + ".branches"
                        )
        );

        new ControlBreedingProgress(
                this,
                20,
                127,
                102,
                14,
                system,
                system.getDiscoveredBranchPercentage()
        );

        if (system.getDiscoveredSecretCount() > 0) {
            new ControlTextCentered(
                    this,
                    155,
                    system.getDiscoveredSecretCount()
                            + "/"
                            + system.getTotalSecretCount()
                            + ' '
                            + Translator.translateToLocal(
                                    DatabaseConstants.BREEDER_KEY
                                            + ".species.secret"
                            )
            );
        }

        new ControlTextCentered(
                this,
                32,
                this.player.getName()
        );

        new ControlTextCentered(
                this,
                44,
                ChatFormatting.ITALIC + system.getEpitome()
        );
    }
}