package dragonshoard.forestry.core.machines.inventory;

import dragonshoard.binnie.core.machines.inventory.ValidatorSprite;
import dragonshoard.forestry.api.genetics.AlleleManager;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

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