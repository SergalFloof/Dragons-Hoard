package dragonshoard.arboretum.core.machines.inventory;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.genetics.AlleleManager;

import java.util.function.Predicate;

public abstract class SlotValidator extends Validator<ItemStack> {

    @Nullable
    private final ValidatorSprite sprite;

    public SlotValidator(@Nullable final ValidatorSprite icon) {
        this.sprite = icon;
    }

    @Nullable
    @OnlyIn(Dist.CLIENT)
    public TextureAtlasSprite getIcon(final boolean input) {
        return this.sprite == null
                ? null
                : this.sprite.getSprite(input).getSprite();
    }

    /**
     * Reusable predicate-backed validator for item inputs. Machine-specific
     * rules stay at the call site while GUI and inventory insertion share
     * the same validation object.
     */
    public static class Custom extends SlotValidator {
        private final Predicate<ItemStack> predicate;
        private final String tooltip;

        public Custom(
                final Predicate<ItemStack> predicate,
                final String tooltip,
                @Nullable final ValidatorSprite icon
        ) {
            super(icon);
            this.predicate = predicate;
            this.tooltip = tooltip;
        }

        @Override
        public boolean isValid(final ItemStack itemStack) {
            return itemStack != null
                    && !itemStack.isEmpty()
                    && this.predicate.test(itemStack);
        }

        @Override
        public String getTooltip() {
            return this.tooltip;
        }
    }

    public static class Item extends SlotValidator {

        private final ItemStack target;

        public Item(final ItemStack target, @Nullable final ValidatorSprite icon) {
            super(icon);
            this.target = target;
        }

        @Override
        public boolean isValid(final ItemStack itemStack) {
            return ItemStack.isSameItemSameTags(itemStack, this.target);
        }

        @Override
        public String getTooltip() {
            return this.target.getHoverName().getString();
        }
    }

    public static class Individual extends SlotValidator {

        public Individual() {
            super(null);
        }

        @Override
        public boolean isValid(final ItemStack itemStack) {
            return AlleleManager.alleleRegistry.getIndividual(itemStack) != null;
        }

        @Override
        public String getTooltip() {
            return "Breedable Individual";
        }
    }
}