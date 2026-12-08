
package dragonshoard.forestry.arboriculture.gui.database;

import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;
import dragonshoard.forestry.api.core.gui.IPoint;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.database.DatabaseConstants;
import dragonshoard.forestry.core.gui.database.DatabaseTab;
import dragonshoard.forestry.core.gui.database.PageAbstract;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.minecraft.control.ControlItemDisplay;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.decor.multifence.FenceType;
import dragonshoard.forestry.decor.multifence.MultiFenceManager;
import dragonshoard.forestry.design.carpentry.CarpentryWoodMaterial;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PagePlanksOverview extends PageAbstract<ItemStack> {

    public PagePlanksOverview(
            final IWidget parent,
            final DatabaseTab tab
    ) {
        super(parent, tab);
    }

    @Override
    public void onValueChanged(final ItemStack species) {
        this.deleteAllChildren();

        final IPoint size = this.getSize();

        new ControlText(
                this,
                new Area(0, 0, size.xPos(), 24),
                species.getHoverName().getString(),
                TextJustification.MIDDLE_CENTER
        );

        new ControlText(
                this,
                new Area(12, 24, size.xPos() - 24, 24),
                Translator.translateToLocal(
                        DatabaseConstants.EXTRATREES_KEY + ".planks.use"
                ),
                TextJustification.MIDDLE_LEFT
        );

        final CarpentryWoodMaterial material =
                MultiFenceManager.getPlankMaterial(species);

        int x = 12;

        if (material != null) {
            final ItemStack fence = MultiFenceManager.createFence(
                    material,
                    material,
                    new FenceType(0),
                    1
            );

            final ItemStack gate = TreeManager.woodAccess.getStack(
                    material.getWoodType(),
                    WoodBlockKind.FENCE_GATE,
                    false
            );

            final ItemStack door = TreeManager.woodAccess.getStack(
                    material.getWoodType(),
                    WoodBlockKind.DOOR,
                    false
            );

            if (!fence.isEmpty()) {
                new ControlItemDisplay(this, x, 48)
                        .setItemStack(fence);
                x += 22;
            }

            if (!gate.isEmpty()) {
                new ControlItemDisplay(this, x, 48)
                        .setItemStack(gate);
                x += 22;
            }

            if (!door.isEmpty()) {
                new ControlItemDisplay(this, x, 48)
                        .setItemStack(door);
                x += 22;
            }
        }

        final ControlText controlDescription = new ControlText(
                this,
                new Area(8, 84, this.getSize().xPos() - 16, 0),
                "",
                TextJustification.MIDDLE_CENTER
        );

        final ControlText controlSignature = new ControlText(
                this,
                new Area(8, 84, this.getSize().xPos() - 16, 0),
                "",
                TextJustification.BOTTOM_RIGHT
        );

        String desc = "";

        if (material != null) {
            desc = material.getDescription();
        }

        final StringBuilder descBody = new StringBuilder("§o");
        String descSig = "";

        if (desc == null || desc.isEmpty()) {
            descBody.append(
                    Translator.translateToLocal(
                            DatabaseConstants.KEY + ".nodescription"
                    )
            );
        } else {
            final String[] descStrings = desc.split("\\|");

            descBody.append(descStrings[0]);

            for (int i = 1; i < descStrings.length - 1; ++i) {
                descBody.append(' ').append(descStrings[i]);
            }

            if (descStrings.length > 1) {
                descSig = descStrings[descStrings.length - 1];
            }
        }

        controlDescription.setValue(descBody + "§r");
        controlSignature.setValue(descSig + "§r");

        final int descHeight = CraftGUI.RENDER.textHeight(
                controlDescription.getValue(),
                controlDescription.getSize().xPos()
        );

        controlSignature.setPosition(
                new Point(
                        controlSignature.getPosition().xPos(),
                        controlDescription.getPosition().yPos()
                                + descHeight + 10
                )
        );
    }
}
