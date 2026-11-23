
package dragonshoard.binnie.extrabees.genetics.effect;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class FireworkCreator {

    public enum Shape {
        Ball,
        LargeBall,
        Star,
        Creeper,
        Burst
    }

    public static class Firework {

        private boolean flicker;
        private boolean trail;
        private final List<Integer> colors;
        private byte shape;

        public Firework() {
            this.flicker = false;
            this.trail = false;
            this.colors = new ArrayList<>();
            this.shape = 0;
        }

        public void setFlicker() {
            this.flicker = true;
        }

        public void setTrail() {
            this.trail = true;
        }

        public void setShape(final Shape shape) {
            this.shape = (byte) shape.ordinal();
        }

        public void addColor(final int color) {
            this.colors.add(color);
        }

        private CompoundTag getNBT() {
            CompoundTag nbt = new CompoundTag();

            if (this.flicker) {
                nbt.putBoolean("Flicker", true);
            }

            if (this.trail) {
                nbt.putBoolean("Trail", true);
            }

            if (this.colors.isEmpty()) {
                this.addColor(16777215);
            }

            int[] colorArray = new int[this.colors.size()];

            for (int i = 0; i < this.colors.size(); i++) {
                colorArray[i] = this.colors.get(i);
            }

            nbt.putIntArray("Colors", colorArray);
            nbt.putByte("Type", this.shape);

            return nbt;
        }

        public ItemStack getFirework() {
            CompoundTag fireworkTag = new CompoundTag();
            CompoundTag fireworks = new CompoundTag();
            ListTag explosions = new ListTag();

            explosions.add(this.getNBT());

            fireworks.put("Explosions", explosions);
            fireworks.putByte("Flight", (byte) 0);

            fireworkTag.put("Fireworks", fireworks);

            ItemStack item = new ItemStack(Items.FIREWORK_ROCKET);
            item.setTag(fireworkTag);

            return item;
        }
    }
}
