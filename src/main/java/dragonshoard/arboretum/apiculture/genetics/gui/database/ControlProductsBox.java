
package dragonshoard.arboretum.apiculture.genetics.gui.database;

import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.core.gui.controls.listbox.ControlListBox;
import dragonshoard.arboretum.core.gui.minecraft.Window;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ControlProductsBox extends ControlListBox<ControlProductsBox.Product> {

    @Nullable
    private IAlleleBeeSpecies species;

    private final Type type;

    public ControlProductsBox(
            IWidget parent,
            int x,
            int y,
            int width,
            int height,
            Type type
    ) {
        super(parent, x, y, width, height, 12);
        this.type = type;
    }

    @Override
    public IWidget createOption(Product value, int y) {
        return new ControlProductsItem(getContent(), value, y);
    }

    public void setSpecies(IAlleleBeeSpecies species) {
        if (species == this.species) {
            return;
        }

        this.species = species;

        if (species == null) {
            setOptions(new ArrayList<>());
            return;
        }

        IAllele[] template =
                BeeManager.beeRoot.getTemplate(species.getUID());

        if (template == null) {
            setOptions(new ArrayList<>());
            return;
        }

        IBeeGenome genome =
                BeeManager.beeRoot.templateAsGenome(template);

        float speed = genome.getSpeed();

        float modeSpeed = BeeManager.beeRoot
                .getBeekeepingMode(Window.get(this).getWorld())
                .getBeeModifier()
                .getProductionModifier(genome, 1.0F);

        List<Product> products = new ArrayList<>();

        if (this.type == Type.PRODUCTS) {
            for (Map.Entry<ItemStack, Float> entry :
                    species.getProductChances().entrySet()) {
                products.add(new Product(
                        entry.getKey(),
                        speed * modeSpeed * entry.getValue()
                ));
            }
        } else {
            for (Map.Entry<ItemStack, Float> entry :
                    species.getSpecialtyChances().entrySet()) {
                products.add(new Product(
                        entry.getKey(),
                        speed * modeSpeed * entry.getValue()
                ));
            }
        }

        setOptions(products);
    }

    enum Type {
        PRODUCTS,
        SPECIALTIES
    }

    static class Product {

        private final ItemStack item;
        private final float chance;

        public Product(ItemStack item, float chance) {
            this.item = item.copy();
            this.chance = chance;
        }

        public ItemStack getItem() {
            return item;
        }

        public float getChance() {
            return chance;
        }
    }
}
