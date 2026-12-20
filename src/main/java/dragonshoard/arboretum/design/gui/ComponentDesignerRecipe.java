package dragonshoard.arboretum.design.gui;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.SlabBlock;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.design.IDesign;
import dragonshoard.arboretum.api.design.IDesignMaterial;
import dragonshoard.arboretum.api.design.IDesignerType;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.component.ComponentRecipe;
import dragonshoard.arboretum.core.machines.errors.ErrorState;
import dragonshoard.arboretum.core.machines.errors.IErrorStateSource;
import dragonshoard.arboretum.core.machines.network.INetwork;
import dragonshoard.arboretum.design.Design;
import dragonshoard.arboretum.design.DesignHelper;
import dragonshoard.arboretum.design.EnumDesign;
import dragonshoard.arboretum.factory.machines.designer.DesignerType;
import dragonshoard.arboretum.registration.BlockRegistration;

import java.util.Map;

public class ComponentDesignerRecipe extends ComponentRecipe
        implements INetwork.GuiNBT, IErrorStateSource {

    private final IDesignerType type;
    private IDesign design;

    public ComponentDesignerRecipe(
            final Machine machine,
            final IDesignerType type
    ) {
        super(machine);
        this.design = EnumDesign.Diamond;
        this.type = type;
    }

    @Override
    public void readFromNBT(final CompoundTag tag) {
        super.readFromNBT(tag);
        this.setDesign(
                Design.getDesignManager().getDesign(tag.getInt("design"))
        );
    }

    @Override
    public CompoundTag writeToNBT(final CompoundTag tag) {
        CompoundTag nbt = super.writeToNBT(tag);

        nbt.putInt(
                "design",
                Design.getDesignManager().getDesignIndex(this.design)
        );

        return nbt;
    }

    @Override
    public boolean isRecipe() {
        return !this.getProduct().isEmpty();
    }

    @Override
    public ItemStack getProduct() {
        final ItemStack plank1 =
                this.getUtil().getStack(DesignerSlots.DESIGN_SLOT_1);
        final ItemStack plank2 =
                this.getUtil().getStack(DesignerSlots.DESIGN_SLOT_2);

        if (plank1.isEmpty() || plank2.isEmpty()) {
            return ItemStack.EMPTY;
        }

        final IDesignMaterial type1 =
                this.type.getSystem().getMaterial(plank1);
        final IDesignMaterial type2 =
                this.type.getSystem().getMaterial(plank2);

        // Slab materials select panel output, replacing the former Panelworker.
        if (this.type == DesignerType.Woodworker
                && isSlab(plank1)
                && isSlab(plank2)) {
            int count = this.getDesign() == EnumDesign.Blank ? 1 : 2;
            ItemStack panel = DesignHelper.getItemStack(
                    BlockRegistration.CARPENTRY_PANEL.get(),
                    type1,
                    type2,
                    this.getDesign()
            );
            panel.setCount(count);
            return panel;
        }

        return this.type.getBlock(type1, type2, this.getDesign());
    }

    private static boolean isSlab(final ItemStack stack) {
        return stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof SlabBlock;
    }

    @Override
    public ItemStack doRecipe(final boolean takeItem) {
        if (!this.isRecipe()) {
            return ItemStack.EMPTY;
        }

        if (this.canWork() != null) {
            return ItemStack.EMPTY;
        }

        final ItemStack product = this.getProduct();

        if (takeItem) {
            final ItemStack firstMaterial = this.getUtil().decreaseStack(
                    DesignerSlots.DESIGN_SLOT_1,
                    1
            );

            if (firstMaterial.isEmpty()) {
                this.getUtil().decreaseStack(
                        DesignerSlots.DESIGN_SLOT_2,
                        1
                );
            } else if (this.design != EnumDesign.Blank) {
                this.getUtil().decreaseStack(
                        DesignerSlots.DESIGN_SLOT_2,
                        1
                );
            }

            this.getUtil().decreaseStack(
                    DesignerSlots.ADHESIVE_SLOT,
                    1
            );
        }

        return product;
    }

    public IDesign getDesign() {
        return this.design;
    }

    private void setDesign(final IDesign design) {
        this.design = design;
    }

    @Override
    @Nullable
    public ErrorState canWork() {
        if (this.getUtil().isSlotEmpty(DesignerSlots.ADHESIVE_SLOT)) {
            return new ErrorState(
                    DesignErrorCode.DESIGNER_NO_ADHESIVE,
                    DesignerSlots.ADHESIVE_SLOT
            );
        }

        return null;
    }

    @Override
    @Nullable
    public ErrorState canProgress() {
        return null;
    }

    @Override
    public void sendGuiNBTToClient(
            final Map<String, CompoundTag> data
    ) {
        final CompoundTag tag = new CompoundTag();

        tag.putShort(
                "d",
                (short) Design.getDesignManager().getDesignIndex(
                        this.getDesign()
                )
        );

        data.put("design", tag);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void receiveGuiNBTOnClient(
            final Player player,
            final String name,
            final CompoundTag nbt
    ) {
        if ("design".equals(name)) {
            this.setDesign(
                    Design.getDesignManager().getDesign(nbt.getShort("d"))
            );
        }
    }

    @Override
    public void receiveGuiNBTOnServer(
            final Player player,
            final String name,
            final CompoundTag nbt
    ) {
        if ("recipe".equals(name)) {
            final ItemStack recipe = this.doRecipe(false);

            if (!recipe.isEmpty()) {
                final ItemStack carriedStack =
                        player.containerMenu.getCarried();

                if (carriedStack.isEmpty()) {
                    player.containerMenu.setCarried(
                            this.doRecipe(true)
                    );
                } else if (ItemStack.isSameItemSameTags(
                        carriedStack,
                        recipe
                )) {
                    final int fit = recipe.getMaxStackSize()
                            - (recipe.getCount() + carriedStack.getCount());

                    if (fit >= 0) {
                        this.doRecipe(true);
                        recipe.grow(carriedStack.getCount());

                        player.containerMenu.setCarried(recipe);
                    }
                }

                player.containerMenu.broadcastChanges();
            }
        } else if ("design".equals(name)) {
            this.setDesign(
                    Design.getDesignManager().getDesign(nbt.getInt("d"))
            );
        }
    }

    public IDesignerType getDesignerType() {
        return this.type;
    }
}