
package dragonshoard.binnie.extratrees.gen;

import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.world.ITreeGenData;
import dragonshoard.forestry.core.worldgen.WorldGenBase;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class TreeGenBase extends WorldGenBase {

    protected ITree tree;
    protected ITreeGenData treeGen;

    protected Level world;
    protected RandomSource rand;

    protected int startX;
    protected int startY;
    protected int startZ;

    protected int girth;
    protected int height;

    protected final int minHeight;
    protected final int maxHeight;
    protected final boolean spawnPods;
    protected final int minPodHeight;

    public TreeGenBase() {
        this.minHeight = 4;
        this.maxHeight = 80;
        this.spawnPods = false;
        this.minPodHeight = 3;
    }

    public TreeGenBase(ITree tree) {
        this();
        this.tree = tree;
        this.treeGen = tree;
    }

    protected final int randBetween(final int a, final int b) {
        return a + this.rand.nextInt(b - a);
    }

    protected final float randBetween(final float a, final float b) {
        return a + this.rand.nextFloat() * (b - a);
    }

    @Override
    public boolean generate(
            Level world,
            RandomSource random,
            BlockPos position,
            boolean force
    ) {
        if (this.tree == null) {
            return false;
        }

        this.world = world;
        this.rand = random;

        this.startX = position.getX();
        this.startY = position.getY();
        this.startZ = position.getZ();

        this.girth = this.tree.getGirth();

        int[] heightRange = this.getHeight();

        if (heightRange == null || heightRange.length < 2
                || heightRange[1] <= heightRange[0]) {
            return false;
        }

        this.height = Math.round(
                this.randBetween(heightRange[0], heightRange[1])
                        * this.tree.getGenome().getHeight()
        );

        this.height = Math.max(
                this.minHeight,
                Math.min(this.height, this.maxHeight)
        );

        BlockPos validPos = this.tree.canGrow(
                world,
                position,
                this.girth,
                this.height
        );

        if (validPos == null) {
            return false;
        }

        this.startX = validPos.getX();
        this.startY = validPos.getY();
        this.startZ = validPos.getZ();

        this.generate();

        return true;
    }

    protected void generate() {
    }

    protected int[] getHeight() {
        // The original values were reversed, which caused nextInt()
        // to receive a negative bound.
        return new int[] { 2, 5 };
    }
}
