
package dragonshoard.forestry.arboriculture.tiles;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.api.arboriculture.IAlleleFruit;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IFruitBearer;
import dragonshoard.forestry.api.genetics.IFruitFamily;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.BlockUtil;

public class TileFruitPod extends BlockEntity implements IFruitBearer {

    private static final short MAX_MATURITY = 2;

    private static final ITreeGenome DEFAULT_GENOME =
            TreeManager.treeRoot.templateAsGenome(
                    TreeManager.treeRoot.getDefaultTemplate());

    private static final IAlleleFruit DEFAULT_ALLELE =
            (IAlleleFruit) AlleleManager.alleleRegistry.getAllele(
                    Constants.MOD_ID + ".fruitCocoa");

    private ITreeGenome genome = DEFAULT_GENOME;
    private IAlleleFruit allele = DEFAULT_ALLELE;

    private short maturity;
    private float yield;

    public TileFruitPod(
            BlockEntityType<TileFruitPod> type,
            BlockPos pos,
            BlockState state) {
        super(type, pos, state);
    }

    public void setProperties(ITreeGenome genome, IAlleleFruit allele, float yield) {
        this.genome = genome;
        this.allele = allele;
        this.yield = yield;
        setChanged();
        sendUpdate();
    }

    /* SAVING AND LOADING */

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putString("UID", allele.getUID());
        tag.putShort("MT", maturity);
        tag.putFloat("SP", yield);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        IAllele stored = AlleleManager.alleleRegistry.getAllele(
                tag.getString("UID"));

        if (stored instanceof IAlleleFruit fruitAllele) {
            allele = fruitAllele;
        } else {
            allele = DEFAULT_ALLELE;
        }

        maturity = tag.getShort("MT");
        yield = tag.getFloat("SP");
    }

    /* UPDATING */

    public void onBlockTick(
            net.minecraft.world.level.Level level,
            BlockPos pos,
            BlockState state,
            RandomSource random) {

        if (canMature() && random.nextFloat() <= yield) {
            addRipeness(0.5F);
        }
    }

    public boolean canMature() {
        return maturity < MAX_MATURITY;
    }

    public short getMaturity() {
        return maturity;
    }

    public ItemStack getPickBlock() {
        Map<ItemStack, Float> products = allele.getProvider().getProducts();

        ItemStack pickBlock = ItemStack.EMPTY;
        float maxChance = 0.0F;

        for (Map.Entry<ItemStack, Float> product : products.entrySet()) {
            if (maxChance < product.getValue()) {
                maxChance = product.getValue();
                pickBlock = product.getKey().copy();
            }
        }

        if (!pickBlock.isEmpty()) {
            pickBlock.setCount(1);
        }

        return pickBlock;
    }

    public NonNullList<ItemStack> getDrops() {
        if (level == null) {
            return NonNullList.create();
        }

        return allele.getProvider().getFruits(
                genome,
                level,
                worldPosition,
                maturity);
    }

    /* NETWORK UPDATES */

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    public void sendUpdate() {
        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();

            level.sendBlockUpdated(
                    worldPosition,
                    state,
                    state,
                    3);
        }
    }

    /* IFRUITBEARER */

    @Override
    public boolean hasFruit() {
        return true;
    }

    @Override
    public IFruitFamily getFruitFamily() {
        return allele.getProvider().getFamily();
    }

    @Override
    public NonNullList<ItemStack> pickFruit(ItemStack tool) {
        NonNullList<ItemStack> fruits = getDrops();

        maturity = 0;

        if (level != null) {
            BlockState oldState = getBlockState();
            BlockState newState = oldState.setValue(CocoaBlock.AGE, 0);

            BlockUtil.setBlockWithBreakSound(
                    level,
                    worldPosition,
                    newState,
                    oldState);
        }

        setChanged();
        sendUpdate();

        return fruits;
    }

    @Override
    public float getRipeness() {
        return (float) maturity / MAX_MATURITY;
    }

    @Override
    public void addRipeness(float add) {
        int previousAge = (int) Math.floor(maturity);

        maturity = (short) Math.min(
                MAX_MATURITY,
                maturity + MAX_MATURITY * add);

        int age = (int) Math.floor(maturity);

        if (level != null && age > previousAge) {
            BlockState state = getBlockState()
                    .setValue(CocoaBlock.AGE, age);

            level.setBlock(worldPosition, state, 3);
        }

        setChanged();
        sendUpdate();
    }
}
