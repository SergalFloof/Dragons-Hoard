
package dragonshoard.arboretum.apiculture.tiles;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import com.mojang.authlib.GameProfile;


import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IBeeHousingInventory;
import dragonshoard.arboretum.api.apiculture.IBeeListener;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBeekeepingLogic;
import dragonshoard.arboretum.api.apiculture.IHiveTile;
import dragonshoard.arboretum.api.apiculture.hives.IHiveRegistry;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.apiculture.ModuleApiculture;
import dragonshoard.arboretum.apiculture.WorldgenBeekeepingLogic;
import dragonshoard.arboretum.apiculture.blocks.BlockBeeHives;
import dragonshoard.arboretum.apiculture.genetics.BeeDefinition;
import dragonshoard.arboretum.apiculture.genetics.alleles.AlleleEffect;
import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.inventory.InventoryAdapter;
import dragonshoard.arboretum.core.network.packets.PacketActiveUpdate;
import dragonshoard.arboretum.core.utils.DamageSourceForestry;
import dragonshoard.arboretum.core.utils.ItemStackUtil;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.core.util.CoreInventoryUtil;
import dragonshoard.core.util.CoreItemStackUtil;
import dragonshoard.core.util.TickHelper;
import dragonshoard.core.world.IActivatable;

public class TileHive extends BlockEntity
        implements IHiveTile, IActivatable, IBeeHousing {


    private static final String TAG_ACTIVE = "active";

    private final InventoryAdapter contained =
            new InventoryAdapter(2, "Contained");

    private final HiveBeeHousingInventory inventory;
    private final WorldgenBeekeepingLogic beeLogic;
    private final IErrorLogic errorLogic;
    private final Predicate<LivingEntity> beeTargetPredicate;
    private final TickHelper tickHelper = new TickHelper();

    @Nullable
    private IBee containedBee;

    private boolean active;
    private boolean angry;
    private int calmTime;

    /**
     * Used to ensure that hive lighting is refreshed.
     */
    private boolean updatedLight;

    public TileHive(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {
        super(type, pos, state);

        inventory = new HiveBeeHousingInventory(this);
        beeLogic = new WorldgenBeekeepingLogic(this);
        errorLogic = ForestryAPI.errorStateRegistry.createErrorLogic();
        beeTargetPredicate = new BeeTargetPredicate(this);
    }

    /**
     * Called by the block entity ticker registered for this block entity.
     */
    public void tick() {
        Level level = getLevel();

        if (level == null || Config.generateBeehivesDebug) {
            return;
        }

        tickHelper.onTick();

        if (level.isClientSide) {
            if (!updatedLight && tickHelper.updateOnInterval(100)) {
                level.getLightEngine().checkBlock(getBlockPos());
                updatedLight = true;
            }

            if (active && tickHelper.updateOnInterval(4)) {
                if (beeLogic.canDoBeeFX()) {
                    beeLogic.doBeeFX();
                }
            }
        } else {
            boolean canWork = beeLogic.canWork();

            if (tickHelper.updateOnInterval(angry ? 10 : 200)) {
                if (calmTime == 0) {
                    if (canWork) {
                        if (angry
                                && ModuleApiculture.hiveDamageOnAttack
                                && (level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL
                                || ModuleApiculture.hivesDamageOnPeaceful)) {

                            AABB boundingBox =
                                    AlleleEffect.getBounding(getContainedBee().getGenome(), this);

                            List<LivingEntity> entities = level.getEntitiesOfClass(
                                    LivingEntity.class,
                                    boundingBox,
                                    beeTargetPredicate
                            );

                            if (!entities.isEmpty()) {
                                Collections.shuffle(entities);

                                LivingEntity entity = entities.get(0);

                                if ((entity instanceof Player
                                        || !ModuleApiculture.hivesDamageOnlyPlayers)
                                        && (!entity.isInWater()
                                        || ModuleApiculture.hivesDamageUnderwater)) {
                                    attack(entity, 2);
                                }
                            }
                        }

                        beeLogic.doWork();
                    }
                } else {
                    calmTime--;
                }
            }

            setActive(calmTime == 0);
        }
    }

    public IBee getContainedBee() {
        if (containedBee == null) {
            IBeeGenome beeGenome = null;

            ItemStack containedStack = contained.getStackInSlot(0);

            if (!containedStack.isEmpty()) {
                IBee bee = BeeManager.beeRoot.getMember(containedStack);

                if (bee != null) {
                    beeGenome = bee.getGenome();
                }
            }

            if (beeGenome == null) {
                beeGenome = getGenomeFromBlock();
            }

            if (beeGenome == null) {
                beeGenome = BeeDefinition.FOREST.getGenome();
            }

            containedBee = BeeManager.beeRoot.getBee(beeGenome);
        }

        return containedBee;
    }

    @Nullable
    private IBeeGenome getGenomeFromBlock() {
        Level level = getLevel();

        if (level == null || !level.isLoaded(getBlockPos())) {
            return null;
        }

        BlockState blockState = level.getBlockState(getBlockPos());

        if (blockState.getBlock() instanceof BlockBeeHives) {
            IHiveRegistry.HiveType hiveType =
                    BlockBeeHives.getHiveType(blockState);

            String speciesUid = hiveType.getSpeciesUid();
            IAllele[] template = BeeManager.beeRoot.getTemplate(speciesUid);

            if (template != null) {
                return BeeManager.beeRoot.templateAsGenome(template);
            }
        }

        return null;
    }

    public void setContained(List<ItemStack> bees) {
        for (ItemStack itemStack : bees) {
        	CoreInventoryUtil.addStack(contained, itemStack, true);
        }

        containedBee = null;
        setChanged();
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        contained.readFromNBT(tag);
        beeLogic.readFromNBT(tag);

        active = tag.getBoolean(TAG_ACTIVE);
        angry = tag.getBoolean("angry");
        calmTime = tag.getInt("calmTime");

        containedBee = null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        contained.writeToNBT(tag);
        beeLogic.writeToNBT(tag);

        tag.putBoolean(TAG_ACTIVE, active);
        tag.putBoolean("angry", angry);
        tag.putInt("calmTime", calmTime);
    }

    @Override
    public void calmBees() {
        calmTime = 5;
        angry = false;
        setActive(false);
        setChanged();
    }

    @Override
    public boolean isAngry() {
        return angry;
    }

    @Override
    public void onAttack(Level level, BlockPos pos, Player player) {
        if (calmTime == 0) {
            angry = true;
            setChanged();
        }
    }

    @Override
    public void onBroken(
            Level level,
            BlockPos pos,
            Player player,
            boolean canHarvest) {

        if (calmTime == 0) {
            attack(player, 10);
        }

        if (canHarvest) {
            for (ItemStack beeStack : CoreInventoryUtil.getStacks(contained)) {
                if (!beeStack.isEmpty()) {
                    CoreItemStackUtil.dropItemStackAsEntity(
                            beeStack,
                            level,
                            pos
                    );
                }
            }
        }
    }

    private static void attack(LivingEntity entity, int maxDamage) {
        double attackAmount = entity.getRandom().nextDouble() / 2.0 + 0.5;
        int damage = (int) (attackAmount * maxDamage);

        if (damage <= 0) {
            return;
        }

        ResourceKey<DamageType> damageTypeKey = ResourceKey.create(
                Registries.DAMAGE_TYPE,
                new ResourceLocation(dragonshoard.arboretum.core.config.Constants.MOD_ID, "bee_hive")
        );

        Holder<DamageType> damageType = entity.level()
                .registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(damageTypeKey);

        DamageSourceForestry damageSourceBeeHive =
                new DamageSourceForestry(damageType);

        // Entities wearing a full set of apiarist's armor are protected.
        int count = BeeManager.armorApiaristHelper.wearsItems(
                entity,
                damageSourceBeeHive.getMsgId(),
                true
        );

        if (entity.getRandom().nextInt(4) >= count) {
            entity.hurt(damageSourceBeeHive, damage);
        }
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void setActive(boolean active) {
        if (this.active == active) {
            return;
        }

        this.active = active;
        setChanged();

        Level level = getLevel();

        if (level != null && !level.isClientSide) {
            NetworkUtil.sendNetworkPacket(
                    new PacketActiveUpdate(this),
                    getBlockPos(),
                    level
            );
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();

        tag.putBoolean(TAG_ACTIVE, active);
        beeLogic.writeToNBT(tag);

        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        super.handleUpdateTag(tag);

        setActive(tag.getBoolean(TAG_ACTIVE));
        beeLogic.readFromNBT(tag);
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet) {
        CompoundTag tag = packet.getTag();

        if (tag != null) {
            handleUpdateTag(tag);
        }
    }

    @Override
    public Iterable<IBeeModifier> getBeeModifiers() {
        return Collections.emptyList();
    }

    @Override
    public Iterable<IBeeListener> getBeeListeners() {
        return Collections.emptyList();
    }

    @Override
    public IBeeHousingInventory getBeeInventory() {
        return inventory;
    }

    @Override
    public IBeekeepingLogic getBeekeepingLogic() {
        return beeLogic;
    }

    @Override
    public EnumTemperature getTemperature() {
        return EnumTemperature.getFromBiome(getBiome(), getBlockPos());
    }

    @Override
    public EnumHumidity getHumidity() {
        float humidity = getBiome().getModifiedClimateSettings().downfall();
        return EnumHumidity.getFromValue(humidity);
    }

    @Override
    public int getBlockLightValue() {
        Level level = getLevel();
        return level != null && level.isDay() ? 15 : 0;
    }

    @Override
    public boolean canBlockSeeTheSky() {
        Level level = getLevel();
        return level != null && level.canSeeSky(getBlockPos());
    }

    @Override
    public boolean isRaining() {
        Level level = getLevel();
        return level != null && level.isRainingAt(getBlockPos().above());
    }

    @Override
    public Level getWorldObj() {
        return getLevel();
    }

    @Override
    public Biome getBiome() {
        Level level = getLevel();

        if (level == null) {
            return null;
        }

        return level.getBiome(getBlockPos()).value();
    }

    @Nullable
    @Override
    public GameProfile getOwner() {
        return null;
    }

    @Override
    public Vec3 getBeeFXCoordinates() {
        BlockPos pos = getBlockPos();

        return new Vec3(
                pos.getX() + 0.5,
                pos.getY() + 0.25,
                pos.getZ() + 0.5
        );
    }

    @Override
    public IErrorLogic getErrorLogic() {
        return errorLogic;
    }

    @Override
    public BlockPos getCoordinates() {
        return getBlockPos();
    }

    private static class BeeTargetPredicate implements Predicate<LivingEntity> {

        private final IHiveTile hive;

        private BeeTargetPredicate(IHiveTile hive) {
            this.hive = hive;
        }

        @Override
        public boolean test(LivingEntity entity) {
            if (entity.isAlive() && !entity.isInvisible()) {
                if (entity instanceof Player player) {
                    return !player.isCreative() && !player.isSpectator();
                }

                if (hive.isAngry()) {
                    return true;
                }

                if (entity instanceof Enemy) {
                    // Do not attack semi-passive vanilla mobs.
                    return !(entity instanceof EnderMan)
                            && !(entity instanceof ZombifiedPiglin);
                }
            }

            return false;
        }
    }
}
