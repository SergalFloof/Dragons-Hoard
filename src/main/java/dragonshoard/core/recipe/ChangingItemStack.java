
/*
 * Copyright (c) 2017 SpaceToad and the BuildCraft team
 *
 * This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0.
 * If a copy of the MPL was not distributed with this file, You can obtain one at
 * https://mozilla.org/MPL/2.0/
 */

package dragonshoard.core.recipe;

import javax.annotation.Nonnull;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import dragonshoard.core.util.ItemStackKey;
import dragonshoard.core.util.StackUtil;

/**
 * Defines an ItemStack that changes between a specified list of stacks.
 * Useful for displaying possible inputs or outputs for recipes that
 * have multiple possible ingredient stacks.
 */
public final class ChangingItemStack extends ChangingObject<ItemStackKey> {

    /**
     * Creates a stack list that iterates through all given stacks.
     */
    public ChangingItemStack(NonNullList<ItemStack> stacks) {
        super(makeListArray(stacks));
    }

    public ChangingItemStack(@Nonnull Ingredient ingredient) {
        super(makeRecipeArray(ingredient));
    }

    public ChangingItemStack(ItemStack stack) {
        super(makeStackArray(stack));
    }

    private static ItemStackKey[] makeListArray(NonNullList<ItemStack> stacks) {
        return makeStackArray(stacks.toArray(new ItemStack[0]));
    }

    private static ItemStackKey[] makeStackArray(ItemStack stack) {
        if (stack.isEmpty()) {
            return new ItemStackKey[] { ItemStackKey.EMPTY };
        }

        return new ItemStackKey[] { new ItemStackKey(stack) };
    }

    private static ItemStackKey[] makeRecipeArray(Ingredient ingredient) {
        return makeStackArray(ingredient.getItems());
    }

    private static ItemStackKey[] makeStackArray(ItemStack[] stacks) {
        if (stacks.length == 0) {
            return new ItemStackKey[] { ItemStackKey.EMPTY };
        }

        ItemStackKey[] array = new ItemStackKey[stacks.length];

        for (int i = 0; i < stacks.length; i++) {
            array[i] = new ItemStackKey(stacks[i]);
        }

        return array;
    }

    public boolean matches(ItemStack target) {
        for (ItemStackKey stack : options) {
            if (StackUtil.isCraftingEquivalent(stack.baseStack, target, false)) {
                return true;
            }
        }

        return false;
    }
}
