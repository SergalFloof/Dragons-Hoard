package dragonshoard.arboretum.botany.tile;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.botany.BotanyAPI;
import dragonshoard.arboretum.api.botany.gardening.EnumSoilType;
import dragonshoard.arboretum.api.botany.gardening.IGardeningManager;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerColor;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerStage;
import dragonshoard.arboretum.api.botany.genetics.IAlleleFlowerSpecies;
import dragonshoard.arboretum.api.botany.genetics.IFlower;
import dragonshoard.arboretum.api.botany.genetics.IFlowerRoot;
import dragonshoard.arboretum.api.botany.genetics.IFlowerType;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.IPollinatable;
import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.api.lepidopterology.IButterfly;
import dragonshoard.arboretum.api.lepidopterology.IButterflyNursery;
import dragonshoard.arboretum.botany.blocks.BlockPlant;
import dragonshoard.arboretum.botany.blocks.PlantType;
import dragonshoard.arboretum.botany.core.BotanyCore;
import dragonshoard.arboretum.botany.genetics.EnumFlowerType;
import dragonshoard.arboretum.botany.genetics.Flower;
import dragonshoard.arboretum.botany.modules.ModuleFlowers;
import dragonshoard.arboretum.botany.modules.ModuleGardening;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.registration.BlockEntityRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import javax.annotation.Nullable;
import java.util.Random;

public class TileEntityFlower extends BlockEntity implements IPollinatable, IButterflyNursery {

    private static final String TAG_FLOWER = "Flower";
    private static final String TAG_SECTION = "section";
    private static final String TAG_OWNER = "owner";
    private static final String TAG_CATERPILLAR = "cater";
    private static final String TAG_CATERPILLAR_TIME = "caterTime";
    private static final String TAG_RENDER_INFO = "renderinfo";

    @Nullable
    private IFlower flower;

    @Nullable
    private GameProfile owner;

    private int section;

    @Nullable
    private FlowerRenderInfo renderInfo;

    @Nullable
    private IButterfly caterpillar;

    private int matureTime;

    public TileEntityFlower(
            BlockEntityType<TileEntityFlower> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);
        flower = null;
        section = 0;
        renderInfo = null;
        matureTime = 0;
    }

    public TileEntityFlower(BlockPos pos, BlockState state) {
        this(BlockEntityRegistration.TILE_FLOWER.get(), pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        if (flower != null) {
            tag.put(TAG_FLOWER, flower.writeToNBT(new CompoundTag()));
        }

        if (owner != null) {
            tag.put(TAG_OWNER, NbtUtils.writeGameProfile(new CompoundTag(), owner));
        }

        if (caterpillar != null) {
            tag.putInt(TAG_CATERPILLAR_TIME, matureTime);
            CompoundTag caterpillarTag = new CompoundTag();
            caterpillar.writeToNBT(caterpillarTag);
            tag.put(TAG_CATERPILLAR, caterpillarTag);
        }

        tag.putInt(TAG_SECTION, getSection());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        if (tag.contains(TAG_FLOWER, CompoundTag.TAG_COMPOUND)) {
            flower = new Flower(tag.getCompound(TAG_FLOWER));

            if (flower.getAge() == 0) {
                flower.setFlowered(false);
            }
        } else {
            flower = null;
        }

        if (tag.contains(TAG_SECTION)) {
            section = tag.getInt(TAG_SECTION);
        }

        if (tag.contains(TAG_OWNER, CompoundTag.TAG_COMPOUND)) {
            owner = NbtUtils.readGameProfile(tag.getCompound(TAG_OWNER));
        }

        if (tag.contains(TAG_CATERPILLAR, CompoundTag.TAG_COMPOUND)
        		&& ForestryAPI.moduleManager != null
                && ForestryAPI.moduleManager.isModuleEnabled(
                		Constants.ASSETS,
                        "lepidopterology"
                )) {
            matureTime = tag.getInt(TAG_CATERPILLAR_TIME);
            caterpillar = ButterflyManager.butterflyRoot.getMember(
                    tag.getCompound(TAG_CATERPILLAR)
            );
        } else {
            caterpillar = null;
            matureTime = 0;
        }

        readRenderInfo(tag);
    }

    public void create(net.minecraft.world.item.ItemStack stack, @Nullable GameProfile owner) {
        IFlower createdFlower = BotanyCore.getFlowerRoot().getMember(stack);

        if (createdFlower != null) {
            create(createdFlower, owner);
        }
    }

    public void create(IFlower flower, @Nullable GameProfile owner) {
        this.flower = flower;

        if (flower.getAge() == 0) {
            flower.setFlowered(false);
        }

        this.owner = owner;
        updateRender(true);
        setChanged();
    }

    @Override
    public String getPlantType() {
        return "plains";
    }

    @Override
    @Nullable
    public IIndividual getPollen() {
        return getFlower();
    }

    @Override
    public boolean canMateWith(IIndividual individual) {
        IFlower currentFlower = getFlower();

        return isBreeding()
                && individual instanceof IFlower
                && currentFlower != null
                && currentFlower.getMate() == null
                && currentFlower.hasFlowered()
                && !currentFlower.isGeneticEqual(individual);
    }

    @Override
    public void mateWith(IIndividual individual) {
        IFlower currentFlower = getFlower();

        if (currentFlower == null || !(individual instanceof IFlower pollen)) {
            return;
        }

        IAlleleFlowerSpecies primary =
                (IAlleleFlowerSpecies) pollen.getGenome().getPrimary();

        IAlleleFlowerSpecies primary2 =
                (IAlleleFlowerSpecies) currentFlower.getGenome().getPrimary();

        if (primary == primary2 || (level != null && level.random.nextInt(4) == 0)) {
            currentFlower.mate(pollen);

            if (level != null) {
                level.sendBlockUpdated(
                        worldPosition,
                        getBlockState(),
                        getBlockState(),
                        Block.UPDATE_CLIENTS
                );
            }

            setChanged();
        }
    }

    @Nullable
    public IFlower getFlower() {
        if (getSection() <= 0 || level == null) {
            return flower;
        }

        BlockEntity tile = level.getBlockEntity(
                worldPosition.below(getSection())
        );

        if (tile instanceof TileEntityFlower flowerTile) {
            return flowerTile.getFlower();
        }

        return null;
    }

    public boolean isBreeding() {
        if (level == null) {
            return false;
        }

        Block roots = level.getBlockState(worldPosition.below()).getBlock();
        return BotanyCore.getGardening().isSoil(roots);
    }

    public void randomUpdate(Random rand) {
        if (level == null) {
            return;
        }

        if (!level.getBlockState(worldPosition).is(ModuleFlowers.flower)) {
            setRemoved();
            return;
        }

        if (getSection() > 0 || flower == null || !isBreeding()) {
            return;
        }

        if (updateState(rand)) {
            return;
        }

        IGardeningManager gardening = BotanyCore.getGardening();
        EnumSoilType soil = gardening.getSoilType(level, worldPosition.below());

        float chanceDispersal = 0.8F;
        chanceDispersal += 0.2F * flower.getGenome().getFertility();
        chanceDispersal *= 1.0F + soil.ordinal() * 0.5F;

        float chancePollinate = 1.0F;
        chancePollinate += 0.25F * flower.getGenome().getFertility();
        chancePollinate *= 1.0F + soil.ordinal() * 0.5F;

        float chanceSelfPollinate = 0.2F * chancePollinate;

        plantOffspring(rand, chanceDispersal);
        mateFlower(rand, chancePollinate, chanceSelfPollinate);
        spawnButterflies();
        matureCaterpillar();
        checkIfDead(false);
        updateRender(true);
    }

    private void mateFlower(
            Random rand,
            float chancePollinate,
            float chanceSelfPollinate
    ) {
        if (level == null || flower == null) {
            return;
        }

        if (rand.nextFloat() < chancePollinate
                && flower.hasFlowered()
                && !flower.isWilted()) {

            for (int tries = 0; tries < 4; ++tries) {
                int x = rand.nextInt(5) - 2;
                int z = rand.nextInt(5) - 2;

                BlockEntity tile = level.getBlockEntity(
                        worldPosition.offset(x, 0, z)
                );

                if (tile instanceof IPollinatable pollinatable
                        && pollinatable.canMateWith(getFlower())) {
                    pollinatable.mateWith(getFlower());
                }
            }
        }

        if (rand.nextFloat() < chanceSelfPollinate
                && flower.hasFlowered()
                && flower.getMate() == null) {
            mateWith(getFlower());
        }
    }

    private void plantOffspring(Random rand, float chanceDispersal) {
        if (level == null || flower == null) {
            return;
        }

        if (rand.nextFloat() < chanceDispersal
                && flower.hasFlowered()
                && !flower.isWilted()
                && flower.getMate() != null) {

            boolean dispersed = false;

            for (int tries = 0; tries < 5 && !dispersed; ++tries) {
                int x = rand.nextInt(3) - 1;
                int z = rand.nextInt(3) - 1;

                BlockPos targetPos = worldPosition.offset(x, 0, z);
                BlockPos soilPos = targetPos.below();

                Block soilBlock = level.getBlockState(soilPos).getBlock();

                if (level.isEmptyBlock(targetPos)
                        && BotanyCore.getGardening().isSoil(soilBlock)) {

                    IFlower offspring = flower.getOffspring(level, worldPosition);

                    if (offspring != null
                            && BotanyCore.getFlowerRoot().plant(
                                    level,
                                    targetPos,
                                    offspring,
                                    getOwner()
                            )) {
                        flower.removeMate();
                        dispersed = true;
                        setChanged();
                    }
                }
            }
        }
    }

    private boolean updateState(Random rand) {
        if (level == null || flower == null) {
            return false;
        }

        float light = level.getMaxLocalRawBrightness(worldPosition);

        if (light < 6.0F) {
            for (int offsetX = -2; offsetX <= 2; ++offsetX) {
                for (int offsetZ = -2; offsetZ <= 2; ++offsetZ) {
                    if (!level.canSeeSky(worldPosition.offset(offsetX, 0, offsetZ))) {
                        light -= 0.5F;
                    }
                }
            }
        }

        IGardeningManager gardening = BotanyCore.getGardening();
        boolean canTolerate = gardening.canTolerate(
                getFlower(),
                level,
                worldPosition
        );

        if (rand.nextFloat() < getFlower().getGenome().getAgeChance()) {
            if (flower.getAge() < 1) {
                if (canTolerate && light > 6.0F) {
                    doFlowerAge();
                }
            } else {
                doFlowerAge();
            }
        }

        if (canTolerate
                && flower.getAge() > 1
                && !flower.isWilted()
                && light > 6.0F) {
            flower.setFlowered(true);
        }

        if (!canTolerate
                && flower.isWilted()
                && rand.nextInt(2 + Math.max(flower.getAge(), 2)) == 0) {
            kill();
            return true;
        }

        if (light < 2.0F && flower.isWilted()) {
            kill();
            return true;
        }

        flower.setWilted(!canTolerate || light < 1.0F);
        setChanged();

        return false;
    }

    private void doFlowerAge() {
        IFlower currentFlower = getFlower();

        if (currentFlower == null || level == null) {
            return;
        }

        currentFlower.age();

        if (currentFlower.getAge() == 1) {
            IFlowerRoot flowerRoot = BotanyCore.getFlowerRoot();
            flowerRoot.onGrowFromSeed(level, worldPosition);

            if (getOwner() != null && getFlower() != null) {
                flowerRoot.getBreedingTracker(level, getOwner())
                        .registerBirth(getFlower());
            }
        }

        setChanged();
    }

    private CompoundTag writeRenderInfo(CompoundTag tag) {
        if (renderInfo != null) {
            CompoundTag renderTag = new CompoundTag();
            renderInfo.writeToNBT(renderTag);
            tag.put(TAG_RENDER_INFO, renderTag);
        }

        return tag;
    }

    private void readRenderInfo(CompoundTag tag) {
        if (tag.contains(TAG_RENDER_INFO, CompoundTag.TAG_COMPOUND)) {
            FlowerRenderInfo info = new FlowerRenderInfo(
                    tag.getCompound(TAG_RENDER_INFO)
            );
            setRender(info);
        } else {
            renderInfo = null;
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        updateRender(true);
        return writeRenderInfo(super.getUpdateTag());
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        super.handleUpdateTag(tag);
        readRenderInfo(tag);
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        if (renderInfo == null && getFlower() != null) {
            renderInfo = new FlowerRenderInfo(getFlower(), this);
        }

        return renderInfo != null
                ? ClientboundBlockEntityDataPacket.create(this)
                : null;
    }

    public void updateRender(boolean update) {
        if (level == null) {
            return;
        }

        if (update && getFlower() != null && getFlower().getGenome() != null) {
            FlowerRenderInfo newInfo = new FlowerRenderInfo(getFlower(), this);

            if (!newInfo.equals(renderInfo)) {
                setRender(newInfo);
            }
        }

        BlockEntity above = level.getBlockEntity(worldPosition.above());

        if (above instanceof TileEntityFlower flowerAbove) {
            flowerAbove.updateRender(true);
        }
    }

    public int getSection() {
        return section;
    }

    public void setSection(int section) {
        this.section = section;
        setChanged();

        if (level != null && !level.isClientSide) {
            updateRender(true);
        }
    }

    public net.minecraft.world.item.ItemStack getItemStack() {
        IFlower currentFlower = getFlower();

        if (currentFlower == null) {
            return net.minecraft.world.item.ItemStack.EMPTY;
        }

        return BotanyAPI.flowerRoot.getMemberStack(
                currentFlower,
                EnumFlowerStage.getStage(currentFlower)
        );
    }

    @Nullable
    private TileEntityFlower getRoot() {
        if (getSection() == 0 || level == null) {
            return null;
        }

        BlockEntity tile = level.getBlockEntity(
                worldPosition.below(getSection())
        );

        return tile instanceof TileEntityFlower flowerTile
                ? flowerTile
                : null;
    }

    public boolean onShear() {
        TileEntityFlower root = getRoot();

        if (root != null) {
            root.onShear();
        }

        IFlower currentFlower = getFlower();

        if (currentFlower == null || currentFlower.getAge() <= 1 || level == null) {
            return false;
        }

        Random rand = new Random();

        IFlower cutting = (IFlower) currentFlower.copy();
        cutting.setAge(0);

        net.minecraft.world.item.ItemStack cuttingStack =
                BotanyCore.getFlowerRoot().getMemberStack(
                        cutting,
                        EnumFlowerStage.SEED
                );

        float spread = 0.7F;
        double xPos = rand.nextFloat() * spread + (1.0F - spread) * 0.5;
        double yPos = rand.nextFloat() * spread + (1.0F - spread) * 0.5;
        double zPos = rand.nextFloat() * spread + (1.0F - spread) * 0.5;

        ItemEntity itemEntity = new ItemEntity(
                level,
                worldPosition.getX() + xPos,
                worldPosition.getY() + yPos,
                worldPosition.getZ() + zPos,
                cuttingStack
        );

        itemEntity.setPickUpDelay(10);
        level.addFreshEntity(itemEntity);

        for (int i = 0; i < currentFlower.getMaxAge(); ++i) {
            if (rand.nextBoolean()) {
                currentFlower.age();

                if (checkIfDead(true)) {
                    return true;
                }
            }
        }

        setChanged();
        return true;
    }

    public boolean checkIfDead(boolean wasCut) {
        if (level == null || flower == null) {
            return false;
        }

        if (getSection() != 0) {
            TileEntityFlower root = getRoot();
            return root != null && root.checkIfDead(wasCut);
        }

        EnumSoilType soil = BotanyCore.getGardening()
                .getSoilType(level, worldPosition);

        int maxAge = (int) (
                flower.getMaxAge() * (1.0F + soil.ordinal() * 0.25F)
        );

        if (flower.getAge() > maxAge) {
            if (!wasCut && flower.getMate() != null) {
                level.removeBlock(worldPosition, false);

                IFlower offspring = flower.getOffspring(
                        level,
                        worldPosition.below()
                );

                BlockEntity above = level.getBlockEntity(worldPosition.above());

                if (above instanceof TileEntityFlower) {
                    level.removeBlock(worldPosition.above(), false);
                }

                if (offspring != null) {
                    BotanyCore.getFlowerRoot().plant(
                            level,
                            worldPosition,
                            offspring,
                            getOwner()
                    );
                }
            } else {
                kill();
            }

            return true;
        }

        return false;
    }

    public void kill() {
        if (level == null || flower == null) {
            return;
        }

        if (flower.getAge() > 0) {
            BlockState deadFlower = ModuleGardening.plant.defaultBlockState()
                    .setValue(
                            BlockPlant.PLANT_TYPE,
                            PlantType.DEAD_FLOWER
                    );

            level.setBlock(worldPosition, deadFlower, Block.UPDATE_ALL);
        } else {
            level.removeBlock(worldPosition, false);
        }

        for (int i = 1; level.getBlockEntity(worldPosition.above(i)) instanceof TileEntityFlower; ++i) {
            level.removeBlock(worldPosition.above(i), false);
        }
    }

    public boolean onBonemeal() {
        IFlower currentFlower = getFlower();

        if (currentFlower == null
                || !isBreeding()
                || currentFlower.isWilted()) {
            return false;
        }

        if (currentFlower.getAge() > 1 && !currentFlower.hasFlowered()) {
            currentFlower.setFlowered(true);
        }

        checkIfDead(false);
        updateRender(true);
        setChanged();

        return true;
    }

    @Nullable
    public GameProfile getOwner() {
        return owner;
    }

    public void setOwner(@Nullable GameProfile owner) {
        this.owner = owner;
        setChanged();
    }

    public void spawnButterflies() {
        // Butterfly spawning is currently disabled.
    }

    private void attemptButterflySpawn(
            ServerLevel level,
            IButterfly butterfly,
            double x,
            double y,
            double z
    ) {
    	if (ForestryAPI.moduleManager != null
                && ForestryAPI.moduleManager.isModuleEnabled(
                		Constants.ASSETS,
                        "lepidopterology"
                )) {
            ButterflyManager.butterflyRoot.spawnButterflyInWorld(
                    level,
                    butterfly.copy(),
                    x,
                    y + 0.10000000149011612,
                    z
            );
        }
    }

    public GameProfile getOwnerName() {
        return getOwner();
    }

    @Override
    public EnumTemperature getTemperature() {
        if (level == null) {
            return EnumTemperature.NORMAL;
        }

        return EnumTemperature.getFromValue(
                level.getBiome(worldPosition).value().getBaseTemperature()
        );
    }

    @Override
    public EnumHumidity getHumidity() {
        if (level == null) {
            return EnumHumidity.NORMAL;
        }

        return EnumHumidity.getFromValue(
                level.getBiome(worldPosition).value()
                        .getModifiedClimateSettings().downfall()
        );
    }

    @Nullable
    @Override
    public IButterfly getCaterpillar() {
        return caterpillar;
    }

    @Override
    public void setCaterpillar(@Nullable IButterfly butterfly) {
        caterpillar = butterfly;
        matureTime = 0;
        setChanged();
    }

    @Nullable
    @Override
    public IIndividual getNanny() {
        return getFlower();
    }

    @Override
    public boolean canNurse(IButterfly butterfly) {
        IFlower currentFlower = getFlower();

        return currentFlower != null
                && !currentFlower.isWilted()
                && currentFlower.getAge() > 1;
    }

    private void matureCaterpillar() {
        // Caterpillar maturation and spawning remain disabled.
    }

    public void setRender(FlowerRenderInfo render) {
        renderInfo = render;
        section = renderInfo.getSection();
        setChanged();

        if (level != null) {
            BlockState state = getBlockState();

            if (!level.isClientSide) {
                level.sendBlockUpdated(
                        worldPosition,
                        state,
                        state,
                        Block.UPDATE_CLIENTS
                );
            } else {
                level.getBlockState(worldPosition);
            }
        }
    }

    public int getAge() {
        return renderInfo == null ? 1 : renderInfo.getAge();
    }

    public int getRenderSection() {
        return renderInfo == null ? 1 : renderInfo.getSection();
    }

    public boolean isWilted() {
        return renderInfo != null && renderInfo.isWilted();
    }

    public boolean isFlowered() {
        return renderInfo == null || renderInfo.isFlowered();
    }

    public int getPrimaryColour() {
        return renderInfo == null
                ? EnumFlowerColor.Red.getFlowerColorAllele().getColor(false)
                : renderInfo.getPrimary().getColor(isWilted());
    }

    public int getSecondaryColour() {
        return renderInfo == null
                ? EnumFlowerColor.Red.getFlowerColorAllele().getColor(false)
                : renderInfo.getSecondary().getColor(isWilted());
    }

    public int getStemColour() {
        return renderInfo == null
                ? EnumFlowerColor.Green.getFlowerColorAllele().getColor(false)
                : renderInfo.getStem().getColor(isWilted());
    }

    public IFlowerType getFlowerType() {
        return renderInfo == null
                ? EnumFlowerType.POPPY
                : renderInfo.getType();
    }

    @Override
    public Biome getBiome() {
        if (level == null) {
            throw new IllegalStateException("Flower tile is not attached to a level.");
        }

        return level.getBiome(worldPosition).value();
    }

    public BlockPos getCoordinates() {
        return worldPosition;
    }

    @Override
    public boolean isPollinated() {
        return isBreeding();
    }

    @Override
    public Level getWorldObj() {
        return level;
    }
}