package dragonshoard.arboretum.core.gui.minecraft.control;


import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.events.EventMouse;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.CustomSlot;
import dragonshoard.arboretum.core.gui.minecraft.GuiCraftGUI;
import dragonshoard.arboretum.core.gui.minecraft.InventoryType;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.minecraft.WindowInventory;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.arboretum.core.machines.inventory.InventorySlot;
import dragonshoard.arboretum.core.machines.inventory.MachineSide;
import dragonshoard.arboretum.core.machines.inventory.SlotValidator;
import dragonshoard.core.util.Translator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.ChatFormatting;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
public class ControlSlot extends ControlSlotBase {

    public static final Map<EnumHighlighting, List<Integer>> highlighting =
            new EnumMap<>(EnumHighlighting.class);

    public static boolean shiftClickActive;

    static {
        for (final EnumHighlighting highlight : EnumHighlighting.values()) {
            highlighting.put(highlight, new ArrayList<>());
        }
    }

    public final Slot slot;

    public ControlSlot(
            final IWidget parent,
            final int x,
            final int y,
            final Slot slot
    ) {
        super(parent, x, y);

        this.slot = slot;

        this.addSelfEventHandler(EventMouse.Down.class, event -> {
            Window superParent = (Window) ControlSlot.this.getTopParent();
            GuiCraftGUI superParentGui = superParent.getGui();
            Minecraft minecraft = superParentGui.getMinecraft();

            final int windowId = superParent.getContainer().containerId;
            final int slotNumber = this.slot.index;
            final int button = event.getButton();

            if (minecraft.gameMode != null) {
                boolean clone = minecraft.options.keyPickItem.matchesMouse(button);

                ClickType clickType;

                if (clone) {
                    clickType = ClickType.CLONE;
                } else if (Screen.hasShiftDown()) {
                    clickType = ClickType.QUICK_MOVE;
                } else {
                    clickType = ClickType.PICKUP;
                }

                minecraft.gameMode.handleInventoryMouseClick(
                        windowId,
                        slotNumber,
                        button,
                        clickType,
                        minecraft.player
                );
            }
        });
    }

    @Override
    public void onRenderBackground(int guiWidth, int guiHeight) {
        CraftGUI.RENDER.texture(
                CraftGUITexture.SLOT,
                Point.ZERO
        );

        final InventorySlot inventorySlot = this.getInventorySlot();

        if (inventorySlot != null) {
            SlotValidator validator = inventorySlot.getValidator();

            if (validator != null) {
                final TextureAtlasSprite icon = validator.getIcon(
                        !inventorySlot.getInputSides().isEmpty()
                );

                if (icon != null
                        && icon != Minecraft.getInstance()
                                .getTextureAtlas(
                                        net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS
                                )
                                .apply(
                                        net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS
                                )) {
                    RenderUtil.drawSprite(new Point(1, 1), icon);
                }
            }
        }
    }

    @Override
    public void onRenderForeground(int guiWidth, int guiHeight) {
        boolean highlighted = false;

        for (final Map.Entry<EnumHighlighting, List<Integer>> highlight
                : ControlSlot.highlighting.entrySet()) {

            if (highlight.getKey() == EnumHighlighting.SHIFT_CLICK
                    && !ControlSlot.shiftClickActive) {
                continue;
            }

            if (highlighted || !highlight.getValue().contains(this.slot.index)) {
                continue;
            }

            highlighted = true;

            final int color = -1442840576
                    + Math.min(highlight.getKey().getColour(), 16777215);

            RenderUtil.drawGradientRect(
                    new Area(1, 1, 16, 16),
                    color,
                    color
            );
        }

        if (!highlighted
                && this.getTopParent().getMousedOverWidget() == this) {

            GuiCraftGUI gui = Window.get(this).getGui();

            if (!gui.getDraggedItem().isEmpty()
                    && !this.slot.mayPlace(gui.getDraggedItem())) {

                RenderUtil.drawGradientRect(
                        new Area(1, 1, 16, 16),
                        -1426089575,
                        -1426089575
                );
            } else {
                RenderUtil.drawGradientRect(
                        new Area(1, 1, 16, 16),
                        -2130706433,
                        -2130706433
                );
            }
        }
    }

    @Override
    public void onRenderOverlay() {
        boolean highlighted = false;

        for (final Map.Entry<EnumHighlighting, List<Integer>> highlight
                : ControlSlot.highlighting.entrySet()) {

            if (highlight.getKey() == EnumHighlighting.SHIFT_CLICK
                    && !ControlSlot.shiftClickActive) {
                continue;
            }

            if (highlighted || !highlight.getValue().contains(this.slot.index)) {
                continue;
            }

            highlighted = true;

            final int color = highlight.getKey().getColour();

            IArea area = this.getArea();

            if (this.getParent() instanceof ControlSlotArray
                    || this.getParent() instanceof ControlPlayerInventory) {

                IArea parentArea = this.getParent().getArea();

                area = new Area(
                        parentArea.pos(),
                        parentArea.size()
                );

                area.setPosition(Point.ZERO.sub(this.getPosition()));
            }

            RenderUtil.setColour(color);

            CraftGUI.RENDER.texture(
                    CraftGUITexture.OUTLINE,
                    area.outset(1)
            );

            RenderUtil.setColour(0xFFFFFFFF);
        }
    }

    @Override
    public void onUpdateClient() {
        super.onUpdateClient();

        if (this.isMouseOver() && Screen.hasShiftDown()) {
            Window.get(this).getContainer().setMouseOverSlot(this.slot);
            ControlSlot.shiftClickActive = true;
        }

        if (Window.get(this).getGui().isHelpMode() && this.isMouseOver()) {
            for (final ControlSlot controlSlot : this.getControlSlots()) {
                ControlSlot.highlighting
                        .get(EnumHighlighting.HELP)
                        .add(controlSlot.slot.index);
            }
        }
    }

    private List<ControlSlot> getControlSlots() {
        final List<ControlSlot> slots = new ArrayList<>();

        if (this.getParent() instanceof ControlSlotArray
                || this.getParent() instanceof ControlPlayerInventory) {

            for (final IWidget child : this.getParent().getChildren()) {
                if (child instanceof ControlSlot controlSlot) {
                    slots.add(controlSlot);
                }
            }
        } else {
            slots.add(this);
        }

        return slots;
    }

    @Override
    public ItemStack getItemStack() {
        return this.slot.getItem();
    }

    @Override
    public void getHelpTooltip(
            final Tooltip tooltip,
            TooltipFlag tooltipFlag
    ) {
        final InventorySlot inventorySlot = this.getInventorySlot();

        if (inventorySlot != null) {
            tooltip.add(inventorySlot.getName());

            if (tooltipFlag.isAdvanced()) {
                Collection<Direction> inputSides =
                        inventorySlot.getInputSides();

                if (!inputSides.isEmpty()) {
                    tooltip.add(
                            ChatFormatting.GRAY
                                    + Translator.translateToLocalFormatted(
                                    		Constants.ARBORETUM_LANG_PREFIX + "." +
                                            "gui.side.insert",
                                            MachineSide.asString(inputSides)
                                    )
                    );
                }

                Collection<Direction> outputSides =
                        inventorySlot.getOutputSides();

                if (!outputSides.isEmpty()) {
                    tooltip.add(
                            ChatFormatting.GRAY
                                    + Translator.translateToLocalFormatted(
                                    		Constants.ARBORETUM_LANG_PREFIX + "." +
                                            "gui.side.extract",
                                            MachineSide.asString(outputSides)
                                    )
                    );
                }

                if (inventorySlot.isReadOnly()) {
                    tooltip.add(
                            ChatFormatting.GRAY
                                    + Translator.translateToLocal(
                                    		Constants.ARBORETUM_LANG_PREFIX + "." +
                                            "gui.slot.pickup.only"
                                    )
                    );
                }
            }
        } else if (this.slot.container instanceof WindowInventory windowInventory) {
            if (tooltipFlag.isAdvanced()) {
                final SlotValidator validator =
                        windowInventory.getValidator(this.slot.getSlotIndex());

                tooltip.add(
                        "Accepts: "
                                + (validator == null
                                        ? "Any Item"
                                        : validator.getTooltip())
                );
            }
        } else if (this.slot.container instanceof Inventory) {
            if (tooltipFlag.isAdvanced()) {
                tooltip.add(
                		Translator.translateToLocal(
                				Constants.ARBORETUM_LANG_PREFIX + "." +
                                "gui.slot.player.inventory"
                        )
                );
            }
        }
    }

    @Nullable
    public InventorySlot getInventorySlot() {
        if (this.slot instanceof CustomSlot customSlot) {
            return customSlot.getInventorySlot();
        }

        return null;
    }

    public static class Builder {

        private final IWidget parent;
        private final int x;
        private final int y;

        public Builder(
                final IWidget parent,
                final int x,
                final int y
        ) {
            this.parent = parent;
            this.x = x;
            this.y = y;
        }

        public ControlSlot assign(final int index) {
            return this.assign(InventoryType.MACHINE, index);
        }

        public ControlSlot assign(
                final InventoryType inventory,
                final int index
        ) {
            Slot slot = ((Window) this.parent.getTopParent())
                    .getContainer()
                    .createClientSlot(inventory, index);

            return new ControlSlot(this.parent, this.x, this.y, slot);
        }
    }
}