package dragonshoard.api.statements;

import java.util.List;
import java.util.Objects;

import javax.annotation.Nonnull;

import dragonshoard.api.core.render.ISprite;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class StatementParameterItemStack implements IStatementParameter {

    @Nonnull
    private static final ItemStack EMPTY_STACK = ItemStack.EMPTY;

    public static final StatementParameterItemStack EMPTY =
            new StatementParameterItemStack();

    @Nonnull
    protected final ItemStack stack;

    public StatementParameterItemStack() {
        this.stack = EMPTY_STACK;
    }

    public StatementParameterItemStack(@Nonnull ItemStack stack) {
        this.stack = stack;
    }

    public StatementParameterItemStack(CompoundTag tag) {
        ItemStack read = ItemStack.of(tag.getCompound("stack"));
        this.stack = read.isEmpty() ? EMPTY_STACK : read;
    }

    @Override
    public void writeToNbt(CompoundTag compound) {
        if (!stack.isEmpty()) {
            compound.put("stack", stack.save(new CompoundTag()));
        }
    }

    @Override
    public ISprite getSprite() {
        return null;
    }

    @Override
    @Nonnull
    public ItemStack getItemStack() {
        return stack;
    }

    @Override
    public StatementParameterItemStack onClick(
            IStatementContainer source,
            IStatement statement,
            ItemStack clickedStack,
            StatementMouseClick mouse
    ) {
        if (clickedStack.isEmpty()) {
            return EMPTY;
        }

        ItemStack newStack = clickedStack.copy();
        newStack.setCount(1);

        return new StatementParameterItemStack(newStack);
    }

    @Override
    public boolean equals(Object object) {
        if (object instanceof StatementParameterItemStack parameter) {
            return ItemStack.matches(stack, parameter.stack);
        }

        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(stack);
    }

    @Override
    public String getDescription() {
        throw new UnsupportedOperationException(
                "Don't call getDescription directly!"
        );
    }

    @Override
    public List<String> getTooltip() {
        if (stack.isEmpty()) {
            return List.of();
        }

        List<String> tooltip = stack.getTooltipLines(
                null,
                TooltipFlag.NORMAL
        ).stream()
                .map(component -> component.getString())
                .collect(java.util.stream.Collectors.toCollection(
                        java.util.ArrayList::new
                ));

        if (!tooltip.isEmpty()) {
            tooltip.set(
                    0,
                    stack.getRarity().color + tooltip.get(0)
            );

            for (int i = 1; i < tooltip.size(); i++) {
                tooltip.set(i, ChatFormatting.GRAY + tooltip.get(i));
            }
        }

        return tooltip;
    }

    @Override
    public String getUniqueTag() {
        return "buildcraft:stack";
    }

    @Override
    public IStatementParameter rotateLeft() {
        return this;
    }

    @Override
    public IStatementParameter[] getPossible(IStatementContainer source) {
        return null;
    }
}