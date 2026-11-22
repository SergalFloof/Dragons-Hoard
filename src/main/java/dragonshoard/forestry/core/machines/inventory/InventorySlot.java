package dragonshoard.forestry.core.machines.inventory;

import dragonshoard.forestry.core.ModId;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

public class InventorySlot extends BaseSlot<ItemStack> {

    private ItemStack content;
    private Type type;

    public InventorySlot(int index, ResourceLocation unlocLocation) {
        super(index, unlocLocation);
        this.content = ItemStack.EMPTY;
        this.type = Type.Standard;
    }

    public boolean isFake() {
        return false;
    }

    @Override
    @Nonnull
    public ItemStack getContent() {
        return this.content.isEmpty() ? ItemStack.EMPTY : this.content;
    }

    public void setContent(ItemStack itemStack) {
        this.content = itemStack;
    }

    public ItemStack getItemStack() {
        return this.content;
    }

    public ItemStack decrStackSize(int amount) {
        if (this.content.isEmpty()) {
            return ItemStack.EMPTY;
        }

        if (this.content.getCount() <= amount) {
            ItemStack stack = this.content.copy();
            this.content = ItemStack.EMPTY;
            return stack;
        }

        ItemStack stack = this.content.copy();
        this.content.shrink(amount);
        stack.setCount(amount);
        return stack;
    }

    @Override
    public void readFromNBT(CompoundTag slotNBT) {
        if (slotNBT.contains("item", CompoundTag.TAG_COMPOUND)) {
            this.content = ItemStack.of(slotNBT.getCompound("item"));
        } else {
            this.content = ItemStack.EMPTY;
        }
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag slotNBT) {
        CompoundTag itemNBT = new CompoundTag();

        if (!this.content.isEmpty()) {
            this.content.save(itemNBT);
        }

        slotNBT.put("item", itemNBT);
        return slotNBT;
    }

    @Override
    public SlotValidator getValidator() {
        return (SlotValidator) super.getValidator();
    }

    public void setType(Type type) {
        this.type = type;

        if (type == Type.Recipe) {
            this.forbidInteraction();
        }
    }

    public boolean isRecipe() {
        return this.type == Type.Recipe;
    }

    @Override
    public String getName() {
        SlotValidator validator = getValidator();

        if (validator != null) {
            return Translator.translateToLocalFormatted(
                    new ResourceLocation(
                            ModId.CORE.getDomain(),
                            "gui.slot.validated"
                    ),
                    validator.getTooltip()
            );
        }

        if (this.unlocLocation == null) {
            return "";
        }

        return Translator.translateToLocal(this.unlocLocation);
    }

    public enum Type {
        Standard,
        Recipe
    }
}