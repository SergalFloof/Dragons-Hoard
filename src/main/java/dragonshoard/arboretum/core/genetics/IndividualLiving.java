
package dragonshoard.arboretum.core.genetics;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IIndividualLiving;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public abstract class IndividualLiving extends Individual implements IIndividualLiving {

    private int health;
    private int maxHealth;

    protected IndividualLiving() {
    }

    protected IndividualLiving(int newHealth) {
        health = maxHealth = newHealth;
    }

    protected IndividualLiving(CompoundTag nbt) {
        super(nbt);
        health = nbt.getInt("Health");
        maxHealth = nbt.getInt("MaxH");
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        nbt = super.writeToNBT(nbt);

        nbt.putInt("Health", health);
        nbt.putInt("MaxH", maxHealth);

        CompoundTag nbtGenome = new CompoundTag();
        getGenome().writeToNBT(nbtGenome);
        nbt.put("Genome", nbtGenome);

        IGenome mate = getMate();

        if (mate != null) {
            CompoundTag nbtMate = new CompoundTag();
            mate.writeToNBT(nbtMate);
            nbt.put("Mate", nbtMate);
        }

        return nbt;
    }

    /* GENERATION */

    @Override
    @Nullable
    public abstract IGenome getMate();

    @Override
    public boolean isAlive() {
        return health > 0;
    }

    @Override
    public int getHealth() {
        return health;
    }

    @Override
    public final void setHealth(int health) {
        if (health < 0) {
            health = 0;
        } else if (health > getMaxHealth()) {
            health = getMaxHealth();
        }

        this.health = health;
    }

    @Override
    public int getMaxHealth() {
        return maxHealth;
    }

    @Override
    public void age(Level world, float lifespanModifier) {
        if (lifespanModifier < 0.001f) {
            setHealth(0);
            return;
        }

        float ageModifier = 1.0f / lifespanModifier;

        while (ageModifier > 1.0f) {
            decreaseHealth();
            ageModifier--;
        }

        if (world.random.nextFloat() < ageModifier) {
            decreaseHealth();
        }
    }

    private void decreaseHealth() {
        if (health > 0) {
            setHealth(health - 1);
        }
    }
}
