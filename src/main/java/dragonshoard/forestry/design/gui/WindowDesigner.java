package dragonshoard.forestry.design.gui;

import dragonshoard.forestry.api.core.gui.events.EventHandlerOrigin;
import dragonshoard.forestry.api.design.IDesignerType;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.controls.ControlTextEdit;
import dragonshoard.forestry.core.gui.controls.scroll.ControlScrollableContent;
import dragonshoard.forestry.core.gui.events.EventTextEdit;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.minecraft.MinecraftGUI;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.minecraft.control.ControlErrorState;
import dragonshoard.forestry.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlot;
import dragonshoard.forestry.core.gui.window.Panel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public class WindowDesigner extends Window {

    private ControlTextEdit textEdit;
    private ControlTileSelect tileSelect;

    public WindowDesigner(Player player, Container inventory, Dist side) {
        super(320, 216, player, inventory, side);

        addEventHandler(
                EventTextEdit.class,
                EventHandlerOrigin.DIRECT_CHILD,
                this,
                event -> tileSelect.refresh(event.getValue())
        );
    }

    @Nullable
    public static Window create(
            Player player,
            @Nullable Container inventory,
            Dist side
    ) {
        if (inventory == null) {
            return null;
        }

        return new WindowDesigner(player, inventory, side);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        setTitle(Machine.getMachine(getInventory())
                .getPackage()
                .getDisplayName());

        new ControlText(
                this,
                new Area(190, 36, 114, 10),
                Translator.translateToLocal(new ResourceLocation(
                        Constants.DESIGN_MOD_ID,
                        "gui.design"
                )),
                TextJustification.TOP_CENTER
        ).setColor(4473924);

        new Panel(this, 188, 48, 118, 126, MinecraftGUI.PanelType.GRAY);

        textEdit = new ControlTextEdit(this, 188, 178, 118, 12);

        ControlScrollableContent scroll =
                new ControlScrollableContent(this, 190, 50, 114, 122, 12);

        scroll.setScrollableContent(
                tileSelect = new ControlTileSelect(scroll, 0, 0)
        );

        new ControlPlayerInventory(this).setPosition(new Point(14, 96));

        new ControlErrorState(this, 76, 65);

        if (getInventory() != null) {
            new ControlSlot.Builder(this, 22, 34)
                    .assign(DesignerSlots.DESIGN_SLOT_1);

            new ControlSlot.Builder(this, 62, 34)
                    .assign(DesignerSlots.DESIGN_SLOT_2);

            new ControlSlot.Builder(this, 42, 64)
                    .assign(DesignerSlots.ADHESIVE_SLOT);

            new ControlRecipeSlot(this, 112, 34);
        }
    }

    @Override
    protected String getModId() {
        return Constants.DESIGN_MOD_ID;
    }

    @Override
    protected String getBackgroundTextureName() {
        return "Designer";
    }

    public IDesignerType getDesignerType() {
        return Machine.getInterface(
                ComponentDesignerRecipe.class,
                getInventory()
        ).getDesignerType();
    }
}