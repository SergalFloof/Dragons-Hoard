package dragonshoard.arboretum.botany.tile;



import dragonshoard.arboretum.api.botany.genetics.EnumFlowerColor;
import dragonshoard.arboretum.api.botany.genetics.IFlower;
import dragonshoard.arboretum.api.botany.genetics.IFlowerColor;
import dragonshoard.arboretum.api.botany.genetics.IFlowerType;
import dragonshoard.arboretum.api.core.INbtWritable;
import dragonshoard.arboretum.botany.genetics.EnumFlowerType;
import net.minecraft.nbt.CompoundTag;

public class FlowerRenderInfo implements INbtWritable {

    private final IFlowerColor primary;
    private final IFlowerColor secondary;
    private final IFlowerColor stem;
    private final IFlowerType type;

    private final byte age;
    private final boolean wilted;
    private final boolean flowered;
    private final byte section;

    public FlowerRenderInfo(IFlower flower, TileEntityFlower tile) {
        this.section = (byte) tile.getSection();

        this.primary = flower.getGenome().getPrimaryColor();
        this.secondary = flower.getGenome().getSecondaryColor();
        this.stem = flower.getGenome().getStemColor();

        this.age = (byte) flower.getAge();
        this.wilted = flower.isWilted();
        this.flowered = flower.hasFlowered();

        this.type = flower.getGenome().getType();
    }

    public FlowerRenderInfo(CompoundTag nbt) {
        this.primary = EnumFlowerColor.get(nbt.getByte("primary"))
                .getFlowerColorAllele();

        this.secondary = EnumFlowerColor.get(nbt.getByte("secondary"))
                .getFlowerColorAllele();

        this.stem = EnumFlowerColor.get(nbt.getByte("stem"))
                .getFlowerColorAllele();

        this.type = EnumFlowerType.VALUES[nbt.getByte("type")];

        this.age = nbt.getByte("age");
        this.section = nbt.getByte("section");

        this.wilted = nbt.getBoolean("wilted");
        this.flowered = nbt.getBoolean("flowered");
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof FlowerRenderInfo other) {
            return other.age == age
                    && other.wilted == wilted
                    && other.flowered == flowered
                    && other.primary == primary
                    && other.secondary == secondary
                    && other.stem == stem
                    && other.type == type;
        }

        return super.equals(obj);
    }

    public IFlowerColor getPrimary() {
        return primary;
    }

    public IFlowerColor getSecondary() {
        return secondary;
    }

    public IFlowerColor getStem() {
        return stem;
    }

    public IFlowerType getType() {
        return type;
    }

    public byte getAge() {
        return age;
    }

    public boolean isWilted() {
        return wilted;
    }

    public boolean isFlowered() {
        return flowered;
    }

    public byte getSection() {
        return section;
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        nbt.putByte("primary", (byte) primary.getID());
        nbt.putByte("secondary", (byte) secondary.getID());
        nbt.putByte("stem", (byte) stem.getID());

        nbt.putByte("type", (byte) type.ordinal());
        nbt.putByte("age", age);
        nbt.putByte("section", section);

        nbt.putBoolean("wilted", wilted);
        nbt.putBoolean("flowered", flowered);

        return nbt;
    }
}