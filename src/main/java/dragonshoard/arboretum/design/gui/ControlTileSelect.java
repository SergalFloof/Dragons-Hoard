package dragonshoard.arboretum.design.gui;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.design.IDesign;
import dragonshoard.arboretum.api.design.IDesignCategory;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.ControlText;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.controls.core.IControlValue;
import dragonshoard.arboretum.core.gui.controls.scroll.IControlScrollable;
import dragonshoard.arboretum.core.gui.events.EventMouse;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.TileEntityMachine;
import dragonshoard.arboretum.design.Design;
import dragonshoard.arboretum.design.EnumDesign;
import dragonshoard.core.util.Translator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ControlTileSelect extends Control
        implements IControlValue<IDesign>, IControlScrollable {

    private IDesign value;
    private final float shownHeight;

    protected ControlTileSelect(
            final IWidget parent,
            final int x,
            final int y
    ) {
        super(
                parent,
                x,
                y,
                102,
                20 * (Design.getDesignManager().getSortedDesigns().size() / 4) + 22
        );

        this.value = EnumDesign.Blank;
        this.shownHeight = 92.0F;

        this.refresh("");
    }

    @Override
    public float getPercentageIndex() {
        return 0.0F;
    }

    @Override
    public void setPercentageIndex(final float index) {
    }

    @Override
    public float getPercentageShown() {
        return 0.0F;
    }

    @Override
    public IDesign getValue() {
        return this.value;
    }

    @Override
    public void setValue(final IDesign value) {
        this.value = value;
    }

    @Override
    public void movePercentage(final float percentage) {
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onUpdateClient() {
        super.onUpdateClient();

        final Object inventory = Window.get(this).getInventory();

        if (!(inventory instanceof TileEntityMachine tile)) {
            return;
        }

        final Machine machine = tile.getMachine();

        if (machine == null
                || !machine.hasComponent(ComponentDesignerRecipe.class)) {
            return;
        }

        final ComponentDesignerRecipe recipe =
                machine.getComponent(ComponentDesignerRecipe.class);

        this.setValue(recipe.getDesign());
    }

    public void refresh(final String filterText) {
        this.deleteAllChildren();

        int cx = 2;
        int cy = 2;

        final String filter = filterText.toLowerCase(Locale.ROOT);

        final Map<IDesignCategory, List<IDesign>> designs =
                new LinkedHashMap<>();

        for (final IDesignCategory category :
                Design.getDesignManager().getAllDesignCategories()) {

            final List<IDesign> categoryDesigns = new ArrayList<>();

            for (final IDesign design : category.getDesigns()) {
                if (filter.isEmpty()
                        || design.getName()
                                .toLowerCase(Locale.ROOT)
                                .contains(filter)) {
                    categoryDesigns.add(design);
                }
            }

            if (!categoryDesigns.isEmpty()) {
                designs.put(category, categoryDesigns);
            }
        }

        for (final Map.Entry<IDesignCategory, List<IDesign>> entry :
                designs.entrySet()) {

            final IDesignCategory category = entry.getKey();

            cx = 2;

            new ControlText(
                    this,
                    new Point(cx, cy + 3),
                    category.getName()
            );

            cy += 16;

            for (final IDesign design : entry.getValue()) {
                if (cx > 90) {
                    cx = 2;
                    cy += 20;
                }

                new ControlTile(this, cx, cy, design);

                cx += 20;
            }

            cy += 20;
        }

        this.setSize(new Point(this.getSize().xPos(), cy));
    }

    @Override
    public float getMovementRange() {
        return 0.0F;
    }

    public static class ControlTile extends Control
            implements IControlValue<IDesign>, ITooltip {

        private IDesign value;

        protected ControlTile(
                final IWidget parent,
                final int x,
                final int y,
                final IDesign value
        ) {
            super(parent, x, y, 18, 18);

            this.value = value;
            this.addAttribute(Attribute.MOUSE_OVER);

            this.addSelfEventHandler(EventMouse.Down.class, event -> {
                final CompoundTag nbt = new CompoundTag();

                nbt.putShort(
                        "d",
                        (short) Design.getDesignManager()
                                .getDesignIndex(this.getValue())
                );

                Window.get(this.getWidget()).sendClientAction(
                        "design",
                        nbt
                );
            });
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public void getTooltip(
                final Tooltip tooltip,
                final TooltipFlag tooltipFlag
        ) {
            String designName = this.getValue().getName();

            // A broken or incorrectly resolved design name must never expose
            // the display name of the empty item stack ("Air").
            if (designName == null
                    || designName.isBlank()
                    || "Air".equalsIgnoreCase(designName)) {
                if (this.getValue() instanceof EnumDesign enumDesign) {
                    designName = enumDesign.name().replaceAll(
                            "([a-z])([A-Z])",
                            "$1 $2"
                    );
                } else {
                    designName = this.getValue().toString();
                }
            }

            tooltip.add(
                    Translator.translateToLocalFormatted(
                            new ResourceLocation(
                                    Constants.ASSETS,
                                    "gui.designer.pattern"
                            ),
                            designName
                    )
            );
        }

        @Override
        public IDesign getValue() {
            return this.value;
        }

        @Override
        public void setValue(final IDesign value) {
            this.value = value;
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public void onRenderBackground(
                final int guiWidth,
                final int guiHeight
        ) {
            CraftGUI.RENDER.texture(
                    CraftGUITexture.SLOT,
                    Point.ZERO
            );
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public void onRenderForeground(
                final int guiWidth,
                final int guiHeight
        ) {
            final ItemStack image = ((WindowDesigner) this.getTopParent())
                    .getDesignerType()
                    .getDisplayStack(this.getValue());

            RenderUtil.drawItem(new Point(1, 1), image);

            final IControlValue<?> parent =
                    (IControlValue<?>) this.getParent();

            if (parent.getValue() != this.getValue()) {
                if (Window.get(this).getMousedOverWidget() == this) {
                    RenderUtil.drawGradientRect(
                            this.getArea().inset(1),
                            1157627903,
                            1157627903
                    );
                } else {
                    RenderUtil.drawGradientRect(
                            this.getArea().inset(1),
                            -1433892728,
                            -1433892728
                    );
                }
            }
        }
    }
}