
package dragonshoard.arboretum.lepidopterology.entities;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import dragonshoard.arboretum.api.arboriculture.EnumGermlingType;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.core.IToolScoop;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.api.lepidopterology.EnumFlutterType;
import dragonshoard.arboretum.api.lepidopterology.IAlleleButterflySpecies;
import dragonshoard.arboretum.api.lepidopterology.IButterfly;
import dragonshoard.arboretum.api.lepidopterology.IButterflyGenome;
import dragonshoard.arboretum.api.lepidopterology.IButterflyRoot;
import dragonshoard.arboretum.api.lepidopterology.IEntityButterfly;
import dragonshoard.arboretum.api.lepidopterology.ILepidopteristTracker;
import dragonshoard.arboretum.lepidopterology.ModuleLepidopterology;
import dragonshoard.arboretum.lepidopterology.genetics.Butterfly;
import dragonshoard.core.util.CoreItemStackUtil;

public class EntityButterfly extends PathfinderMob implements IEntityButterfly {

    public static final int COOLDOWNS = 1500;

    private static final EntityDataAccessor<String> DATA_SPECIES =
            SynchedEntityData.defineId(EntityButterfly.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> DATA_SIZE =
            SynchedEntityData.defineId(EntityButterfly.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> DATA_STATE =
            SynchedEntityData.defineId(EntityButterfly.class, EntityDataSerializers.BYTE);

    private static final float DEFAULT_BUTTERFLY_SIZE = 0.75F;
    private static final EnumButterflyState DEFAULT_STATE = EnumButterflyState.FLYING;

    public static final int EXHAUSTION_REST = 1000;
    public static final int EXHAUSTION_CONSUMPTION = 100 * EXHAUSTION_REST;

    @Nullable
    private Vec3 flightTarget;

    private int exhaustion;

    private IButterfly contained = ButterflyManager.butterflyRoot.templateAsIndividual(
            ButterflyManager.butterflyRoot.getDefaultTemplate());

    @Nullable
    private IIndividual pollen;

    public int cooldownPollination;
    public int cooldownEgg;
    public int cooldownMate;

    @Nullable
    private IAlleleButterflySpecies species;

    private float size = DEFAULT_BUTTERFLY_SIZE;
    private EnumButterflyState state = DEFAULT_STATE;

    @Nullable
    private ResourceLocation textureResource;

    public EntityButterfly(EntityType<? extends EntityButterfly> entityType, Level level) {
        super(entityType, level);
        setDefaults();
    }

    public EntityButterfly(EntityType<? extends EntityButterfly> entityType, Level level,
                           IButterfly butterfly, BlockPos homePos) {
        super(entityType, level);
        setDefaults();
        setIndividual(butterfly);
        restrictTo(homePos, ModuleLepidopterology.maxDistance);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.1D);
    }

    private void setDefaults() {
        goalSelector.addGoal(8, new AIButterflyFlee(this));
        goalSelector.addGoal(9, new AIButterflyMate(this));
        goalSelector.addGoal(10, new AIButterflyPollinate(this));
        goalSelector.addGoal(11, new AIButterflyRest(this));
        goalSelector.addGoal(12, new AIButterflyRise(this));
        goalSelector.addGoal(12, new AIButterflyWander(this));
    }

    @Override
    public PathfinderMob getEntity() {
        return this;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DATA_SPECIES, "");
        entityData.define(DATA_SIZE, (int) (DEFAULT_BUTTERFLY_SIZE * 100));
        entityData.define(DATA_STATE, (byte) DEFAULT_STATE.ordinal());
    }

    /* SAVING & LOADING */

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        CompoundTag butterflyTag = new CompoundTag();
        contained.writeToNBT(butterflyTag);
        tag.put("BTFLY", butterflyTag);

        if (pollen != null) {
            CompoundTag pollenTag = new CompoundTag();
            pollenTag.putString("Root", pollen.getGenome().getSpeciesRoot().getUID());
            pollen.writeToNBT(pollenTag);
            tag.put("PLN", pollenTag);
        }

        tag.putByte("STATE", (byte) getState().ordinal());
        tag.putInt("EXH", exhaustion);

        BlockPos home = getRestrictCenter();
        tag.putInt("homeX", home.getX());
        tag.putInt("homeY", home.getY());
        tag.putInt("homeZ", home.getZ());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        IButterfly butterfly = null;
        if (tag.contains("BTFLY", CompoundTag.TAG_COMPOUND)) {
            butterfly = new Butterfly(tag.getCompound("BTFLY"));
        }
        setIndividual(butterfly);

        pollen = null;
        if (tag.contains("PLN", CompoundTag.TAG_COMPOUND)) {
            CompoundTag pollenTag = tag.getCompound("PLN");
            ISpeciesRoot root;

            if (pollenTag.contains("Root", CompoundTag.TAG_STRING)) {
                root = AlleleManager.alleleRegistry.getSpeciesRoot(pollenTag.getString("Root"));
            } else {
                root = TreeManager.treeRoot;
            }

            if (root != null) {
                pollen = root.getMember(pollenTag);
            }
        }

        int stateOrdinal = tag.getByte("STATE");
        if (stateOrdinal >= 0 && stateOrdinal < EnumButterflyState.VALUES.length) {
            setState(EnumButterflyState.VALUES[stateOrdinal]);
        }

        exhaustion = tag.getInt("EXH");

        BlockPos home = new BlockPos(
                tag.getInt("homeX"),
                tag.getInt("homeY"),
                tag.getInt("homeZ")
        );
        restrictTo(home, ModuleLepidopterology.maxDistance);
    }

    public float getWingFlap(float partialTickTime) {
        int offset = species != null ? species.getUID().hashCode() : random.nextInt();
        return getState().getWingFlap(this, offset, partialTickTime);
    }

    /* STATE */

    public void setState(EnumButterflyState state) {
        if (this.state != state) {
            this.state = state;

            if (!level().isClientSide) {
                entityData.set(DATA_STATE, (byte) state.ordinal());
            }
        }
    }

    public EnumButterflyState getState() {
        return state;
    }

    public float getSize() {
        return size;
    }

    public float getSpeed() {
        return contained.getGenome().getSpeed();
    }

    /* DESTINATION */

    @Nullable
    public Vec3 getDestination() {
        return flightTarget;
    }

    public void setDestination(@Nullable Vec3 destination) {
        flightTarget = destination;
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        if (!level.hasChunkAt(pos)) {
            return -100.0F;
        }

        float weight = 0.0F;
        double distanceToHome = getRestrictCenter().distToCenterSqr(
                pos.getX(), pos.getY(), pos.getZ());

        if (!isWithinHomeDistanceFromPosition(distanceToHome)) {
            weight -= 7.5F + (float) (0.005D * (distanceToHome / 4.0D));
        }

        if (!getButterfly().isAcceptedEnvironment(level(), pos.getX(), pos.getY(), pos.getZ())) {
            weight -= 15.0F;
        }

        if (!level().getEntitiesOfClass(
                EntityButterfly.class,
                new AABB(
                        pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1
                )
        ).isEmpty()) {
            weight -= 1.0F;
        }

        int depth = getFluidDepth(pos);
        if (depth > 0) {
            weight -= 0.1F * depth;
        } else {
            BlockState blockState = level().getBlockState(pos);
            Block block = blockState.getBlock();

            if (block instanceof FlowerBlock) {
                weight += 2.0F;
            } else if (blockState.is(net.minecraft.tags.BlockTags.FLOWERS)) {
                weight += 1.5F;
            } else if (blockState.is(net.minecraft.tags.BlockTags.SMALL_FLOWERS)
                    || blockState.is(net.minecraft.tags.BlockTags.TALL_FLOWERS)) {
                weight += 1.0F;
            } else if (blockState.is(net.minecraft.tags.BlockTags.LEAVES)) {
                weight += 1.0F;
            }

            BlockPos belowPos = pos.below();
            BlockState belowState = level().getBlockState(belowPos);
            Block blockBelow = belowState.getBlock();

            if (belowState.is(net.minecraft.tags.BlockTags.LEAVES)) {
                weight += 2.5F;
            } else if (blockBelow instanceof FenceBlock || blockBelow instanceof WallBlock) {
                weight += 1.0F;
            }
        }

        weight += level().getBrightness(LightLayer.BLOCK, pos) / 15.0F;
        return weight;
    }

    private boolean isWithinHomeDistanceFromPosition(double distanceToHome) {
        double maximumDistance = getRestrictRadius();
        return distanceToHome < maximumDistance * maximumDistance;
    }

    private int getFluidDepth(BlockPos pos) {
        LevelChunk chunk = level().getChunkAt(pos);
        int depth = 0;

        for (int y = level().getMaxBuildHeight() - 1;
             y > level().getMinBuildHeight(); --y) {

            BlockPos columnPos = new BlockPos(pos.getX(), y, pos.getZ());
            BlockState blockState = chunk.getBlockState(columnPos);

            if (!blockState.getFluidState().isEmpty()) {
                depth++;
            } else if (!blockState.isAir()) {
                break;
            }
        }

        return depth;
    }

    /* POLLEN */

    @Override
    @Nullable
    public IIndividual getPollen() {
        return pollen;
    }

    @Override
    public void setPollen(@Nullable IIndividual pollen) {
        this.pollen = pollen;
    }

    /* EXHAUSTION */

    @Override
    public void changeExhaustion(int change) {
        exhaustion = Math.max(0, exhaustion + change);
    }

    @Override
    public int getExhaustion() {
        return exhaustion;
    }

    /* FLYING ABILITY */

    public boolean canFly() {
        return contained.canTakeFlight(level(), getX(), getY(), getZ());
    }

    public void setIndividual(@Nullable IButterfly butterfly) {
        if (butterfly == null) {
            butterfly = ButterflyManager.butterflyRoot.templateAsIndividual(
                    ButterflyManager.butterflyRoot.getDefaultTemplate());
        }

        contained = butterfly;

        IButterflyGenome genome = contained.getGenome();

        size = genome.getSize();
        species = genome.getPrimary();

        if (!level().isClientSide) {
            entityData.set(DATA_SIZE, (int) (size * 100));
            entityData.set(DATA_SPECIES, species.getUID());
        } else {
            textureResource = ResourceLocation.tryParse(species.getEntityTexture());
        }
    }

    @Override
    public IButterfly getButterfly() {
        return contained;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData spawnData,
                                        @Nullable CompoundTag dataTag) {
        if (!this.level().isClientSide) {
            setIndividual(contained);
        }

        return super.finalizeSpawn(level, difficulty, spawnType, spawnData, dataTag);
    }

    @Override
    public Component getName() {
        if (species == null) {
            return super.getName();
        }

        return Component.literal(species.getAlleleName());
    }

    public boolean isRenderable() {
        return species != null;
    }

    @Nullable
    public ResourceLocation getTexture() {
        return textureResource;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Override
    public boolean isNoAi() {
        return false;
    }

    @Override
    public void checkDespawn() {
        if (ModuleLepidopterology.maxLifespan > 0
                && tickCount > ModuleLepidopterology.maxLifespan) {
            discard();
        } else {
            super.checkDespawn();
        }
    }

    /* INTERACTION */

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isAlive()) {
            return InteractionResult.PASS;
        }

        ItemStack stack = player.getItemInHand(hand);

        if (stack.getItem() instanceof IToolScoop) {
            if (!level().isClientSide) {
                IButterflyRoot root = contained.getGenome().getPrimary().getRoot();
                ILepidopteristTracker tracker = root.getBreedingTracker(
                        level(), player.getGameProfile());
                ItemStack itemStack = root.getMemberStack(
                        contained.copy(), EnumFlutterType.BUTTERFLY);

                tracker.registerCatch(contained);
                CoreItemStackUtil.dropItemStackAsEntity(
                        itemStack, level(), getX(), getY(), getZ());
                discard();
            } else {
                player.swing(hand, true);
            }

            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        return super.mobInteract(player, hand);
    }

    /* LOOT */

    @Override
    protected void dropCustomDeathLoot(DamageSource damageSource, int lootingLevel,
                                       boolean recentlyHit) {
        super.dropCustomDeathLoot(damageSource, lootingLevel, recentlyHit);

        for (ItemStack stack : contained.getLootDrop(this, recentlyHit, lootingLevel)) {
            CoreItemStackUtil.dropItemStackAsEntity(
                    stack, level(), getX(), getY(), getZ());
        }

        IIndividual currentPollen = getPollen();
        if (currentPollen != null) {
            ISpeciesRoot root = AlleleManager.alleleRegistry.getSpeciesRoot(currentPollen);

            if (root != null) {
                ItemStack pollenStack = root.getMemberStack(
                        currentPollen, EnumGermlingType.POLLEN);
                CoreItemStackUtil.dropItemStackAsEntity(
                        pollenStack, level(), getX(), getY(), getZ());
            }
        }
    }

    /* UPDATING */

    @Override
    public void tick() {
        super.tick();

        if (level().isClientSide) {
            if (species == null) {
                String speciesUid = entityData.get(DATA_SPECIES);
                IAllele allele = AlleleManager.alleleRegistry.getAllele(speciesUid);

                if (allele instanceof IAlleleButterflySpecies butterflySpecies) {
                    species = butterflySpecies;
                    textureResource = ResourceLocation.tryParse(species.getEntityTexture());
                    size = entityData.get(DATA_SIZE) / 100.0F;
                }
            }

            byte stateOrdinal = entityData.get(DATA_STATE);
            if (stateOrdinal >= 0 && stateOrdinal < EnumButterflyState.VALUES.length
                    && state.ordinal() != stateOrdinal) {
                setState(EnumButterflyState.VALUES[stateOrdinal]);
            }
        }

        setDeltaMovement(getDeltaMovement().multiply(1.0D, 0.6D, 1.0D));

        if (exhaustion > EXHAUSTION_CONSUMPTION && random.nextInt(20) == 0) {
            hurt(damageSources().generic(), 1.0F);
        }

        if (ModuleLepidopterology.maxLifespan > 0
                && tickCount > ModuleLepidopterology.maxLifespan) {
            hurt(damageSources().generic(), 1.0F);
        }

        if (cooldownEgg > 0) {
            cooldownEgg--;
        }
        if (cooldownPollination > 0) {
            cooldownPollination--;
        }
        if (cooldownMate > 0) {
            cooldownMate--;
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();

        if (getState().doesMovement && flightTarget != null) {
            double diffX = flightTarget.x + 0.5D - getX();
            double diffY = flightTarget.y + 0.1D - getY();
            double diffZ = flightTarget.z + 0.5D - getZ();

            Vec3 movement = getDeltaMovement();

            double motionX = movement.x
                    + (Math.signum(diffX) * 0.5D - movement.x) * 0.1D;
            double motionY = movement.y
                    + (Math.signum(diffY) * 0.7D - movement.y) * 0.1D;
            double motionZ = movement.z
                    + (Math.signum(diffZ) * 0.5D - movement.z) * 0.1D;

            setDeltaMovement(motionX, motionY, motionZ);

            float horizontal = (float) (Math.atan2(motionZ, motionX)
                    * 180.0D / Math.PI) - 90.0F;
            setYRot(getYRot() + Mth.wrapDegrees(horizontal - getYRot()));

            setSpeed(contained.getGenome().getSpeed());
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier,
                                   DamageSource damageSource) {
        return false;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    public float getSoundVolume() {
        return 0.1F;
    }

    @Override
    public ItemStack getPickResult() {
        if (species == null) {
            return ItemStack.EMPTY;
        }

        IButterflyRoot root = species.getRoot();
        IAllele[] template = root.getTemplate(species);
        IButterfly butterfly = root.templateAsIndividual(template);
        return root.getMemberStack(butterfly, EnumFlutterType.BUTTERFLY);
    }

    @Override
    public boolean canMateWith(IEntityButterfly butterfly) {
        if (butterfly.getButterfly().getMate() != null) {
            return false;
        }
        if (getButterfly().getMate() != null) {
            return false;
        }
        return !getButterfly().isGeneticEqual(butterfly.getButterfly());
    }

    @Override
    public boolean canMate() {
        return cooldownMate <= 0;
    }
}
