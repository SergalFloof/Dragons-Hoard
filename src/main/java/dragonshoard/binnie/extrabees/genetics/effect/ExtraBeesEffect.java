
package dragonshoard.binnie.extrabees.genetics.effect;

import dragonshoard.binnie.extrabees.genetics.ExtraBeesFlowers;
import dragonshoard.binnie.extrabees.modules.ModuleCore;
import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.IAlleleBeeEffect;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.apiculture.IBeekeepingLogic;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IEffectData;
import dragonshoard.forestry.apiculture.genetics.alleles.AlleleEffect;
import dragonshoard.forestry.core.ModId;
import dragonshoard.forestry.core.render.ParticleRender;
import dragonshoard.forestry.core.utils.Translator;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.item.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public enum ExtraBeesEffect implements IAlleleBeeEffect {

    ECTOPLASM {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome,
                IEffectData storedData,
                IBeeHousing housing,
                Level level,
                BlockPos position
        ) {
            if (level.random.nextInt(100) < 4) {
                BlockPos below = position.below();

                if (level.isEmptyBlock(position)
                        && (level.getBlockState(below).isSolid()
                        || level.getBlockState(below).getBlock() == ModuleCore.ectoplasm)) {
                    level.setBlock(position, ModuleCore.ectoplasm.defaultBlockState(), 3);
                }
            }

            return storedData;
        }
    },

    ACID {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome,
                IEffectData storedData,
                IBeeHousing housing,
                Level level,
                BlockPos position
        ) {
            if (level.random.nextInt(100) < 6) {
                doAcid(level, position);
            }

            return storedData;
        }
    },

    SPAWN_ZOMBIE {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            placeMob(level, position, "zombie");
            return storedData;
        }
    },

    SPAWN_SKELETON {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            placeMob(level, position, "skeleton");
            return storedData;
        }
    },

    SPAWN_CREEPER {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            placeMob(level, position, "creeper");
            return storedData;
        }
    },

    LIGHTNING {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            if (level.random.nextInt(100) < 1
                    && level.canSeeSky(position)
                    && level instanceof ServerLevel) {

                level.addFreshEntity(new EntityBeeLightning(
                        level,
                        position.getX(),
                        position.getY(),
                        position.getZ()
                ));
            }

            return storedData;
        }
    },

    RADIOACTIVE {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            for (LivingEntity entity :
                    this.getEntities(LivingEntity.class, genome, housing)) {

                int damage = 4;

                if (entity instanceof Player player) {
                    int count = wearsItems(player);

                    if (count > 3) {
                        continue;
                    }

                    if (count > 2) {
                        damage = 1;
                    } else if (count > 1) {
                        damage = 2;
                    } else if (count > 0) {
                        damage = 3;
                    }
                }

                entity.hurt(level.damageSources().generic(), damage);
            }

            return storedData;
        }
    },

    METEOR {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            if (level.random.nextInt(100) < 1
                    && level.canSeeSky(position)) {

                level.addFreshEntity(new SmallFireball(
                        level,
                        position.getX(),
                        position.getY() + 64,
                        position.getZ(),
                        0.0D,
                        -0.6D,
                        0.0D
                ));
            }

            return storedData;
        }
    },

    HUNGER {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            for (Player player :
                    this.getEntities(Player.class, genome, housing)) {

                if (level.random.nextInt(4) < wearsItems(player)) {
                    continue;
                }

                player.getFoodData().addExhaustion(4.0F);
                player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100));
            }

            return storedData;
        }
    },

    FOOD {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            for (Player player :
                    this.getEntities(Player.class, genome, housing)) {

                player.getFoodData().eat(2, 0.2F);
            }

            return storedData;
        }
    },

    BLINDNESS {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            addPotionEffect(genome, housing, level, MobEffects.BLINDNESS);
            return storedData;
        }
    },

    CONFUSION {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            addPotionEffect(genome, housing, level, MobEffects.CONFUSION);
            return storedData;
        }
    },

    FIREWORKS {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            if (level.random.nextInt(8) < 1) {
                FireworkCreator.Firework firework =
                        new FireworkCreator.Firework();

                firework.setShape(FireworkCreator.Shape.Ball);
                firework.addColor(genome.getPrimary().getSpriteColour(0));
                firework.addColor(genome.getPrimary().getSpriteColour(0));
                firework.addColor(genome.getPrimary().getSpriteColour(1));
                firework.addColor(genome.getSecondary().getSpriteColour(0));
                firework.addColor(genome.getSecondary().getSpriteColour(0));
                firework.addColor(genome.getPrimary().getSpriteColour(1));
                firework.setTrail();

                if (level.canSeeSky(position)) {
                    FireworkRocketEntity rocket = new FireworkRocketEntity(
                            level,
                            firework.getFirework(),
                            position.getX(),
                            position.getY(),
                            position.getZ(),
                            true
                    );

                    level.addFreshEntity(rocket);
                }
            }

            return storedData;
        }
    },

    FESTIVAL {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            if (level.random.nextInt(12) < 1) {
                FireworkCreator.Firework firework =
                        new FireworkCreator.Firework();

                if (level.canSeeSky(position)) {
                    FireworkRocketEntity rocket = new FireworkRocketEntity(
                            level,
                            firework.getFirework(),
                            position.getX(),
                            position.getY(),
                            position.getZ(),
                            true
                    );

                    level.addFreshEntity(rocket);
                }
            }

            return storedData;
        }
    },

    BIRTHDAY {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            if (level.random.nextInt(12) < 1) {
                FireworkCreator.Firework firework =
                        new FireworkCreator.Firework();

                firework.setShape(FireworkCreator.Shape.Star);
                firework.addColor(16768256);

                for (Birthday birthday : birthdays) {
                    if (birthday.isToday()) {
                        firework.addColor(16711680);
                        firework.addColor(65280);
                        firework.addColor(255);
                        firework.setTrail();
                        break;
                    }
                }

                if (level.canSeeSky(position)) {
                    FireworkRocketEntity rocket = new FireworkRocketEntity(
                            level,
                            firework.getFirework(),
                            position.getX(),
                            position.getY(),
                            position.getZ(),
                            true
                    );

                    level.addFreshEntity(rocket);
                }
            }

            return storedData;
        }
    },

    TELEPORT {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            if (level.random.nextInt(80) > 1) {
                return storedData;
            }

            List<Entity> entities =
                    this.getEntities(Entity.class, genome, housing);

            if (entities.isEmpty()) {
                return storedData;
            }

            Entity entity = entities.get(level.random.nextInt(entities.size()));

            if (!(entity instanceof LivingEntity livingEntity)) {
                return storedData;
            }

            int y = Math.max(4, position.getY());

            if (!level.isEmptyBlock(position)
                    || !level.isEmptyBlock(position.above())) {
                return storedData;
            }

            entity.teleportTo(position.getX(), y, position.getZ());

            livingEntity.addEffect(
                    new MobEffectInstance(MobEffects.CONFUSION, 160, 10)
            );

            return storedData;
        }
    },

    GRAVITY {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            for (Entity entity :
                    this.getEntities(Entity.class, genome, housing)) {

                double strengthMultiplier =
                        entity instanceof Player ? 100.0D : 1.0D;

                double posX = position.getX() - entity.getX();
                double posY = position.getY() - entity.getY();
                double posZ = position.getZ() - entity.getZ();

                double distanceSquared =
                        posX * posX + posY * posY + posZ * posZ;

                if (distanceSquared < 2.0D) {
                    return storedData;
                }

                double strength =
                        0.5D / distanceSquared * strengthMultiplier;

                entity.push(
                        posX * strength,
                        posY * strength,
                        posZ * strength
                );
            }

            return storedData;
        }
    },

    THIEF {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            for (Player player :
                    this.getEntities(Player.class, genome, housing)) {

                double posX = position.getX() - player.getX();
                double posY = position.getY() - player.getY();
                double posZ = position.getZ() - player.getZ();

                double distanceSquared =
                        posX * posX + posY * posY + posZ * posZ;

                if (distanceSquared < 2.0D) {
                    return storedData;
                }

                double strength = 0.5D / distanceSquared;

                player.push(
                        -posX * strength,
                        -posY * strength,
                        -posZ * strength
                );
            }

            return storedData;
        }
    },

    WITHER {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            addPotionEffect(genome, housing, level, MobEffects.WITHER);
            return storedData;
        }
    },

    WATER {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            if (level.random.nextInt(120) > 1) {
                return storedData;
            }

            var blockEntity = level.getBlockEntity(position);

            if (blockEntity != null) {
                blockEntity.getCapability(
                        ForgeCapabilities.FLUID_HANDLER,
                        net.minecraft.core.Direction.UP
                ).ifPresent(handler -> handler.fill(
                        new FluidStack(Fluids.WATER, 100),
                        IFluidHandler.FluidAction.EXECUTE
                ));
            }

            return storedData;
        }
    },

    SLOW {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            addPotionEffect(genome, housing, level, MobEffects.WEAKNESS);
            return storedData;
        }
    },

    BONEMEAL_SAPLING {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            if (level.random.nextInt(20) > 1) {
                return storedData;
            }

            if (ExtraBeesFlowers.SAPLING.isAcceptedFlower(level, position)) {
                applyBonemeal(level, position);
            }

            return storedData;
        }
    },

    BONEMEAL_FRUIT {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            if (level.random.nextInt(20) > 1) {
                return storedData;
            }

            if (ExtraBeesFlowers.FRUIT.isAcceptedFlower(level, position)) {
                applyBonemeal(level, position);
            }

            return storedData;
        }
    },

    BONEMEAL_MUSHROOM {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            if (level.random.nextInt(20) > 1) {
                return storedData;
            }

            Block block = level.getBlockState(position).getBlock();

            if (block == Blocks.BROWN_MUSHROOM
                    || block == Blocks.RED_MUSHROOM) {
                applyBonemeal(level, position);
            }

            return storedData;
        }
    },

    POWER {
        @Override
        protected IEffectData doEffect(
                IBeeGenome genome, IEffectData storedData,
                IBeeHousing housing, Level level, BlockPos position
        ) {
            var blockEntity = level.getBlockEntity(position);

            if (blockEntity != null) {
                blockEntity.getCapability(
                        ForgeCapabilities.ENERGY,
                        net.minecraft.core.Direction.UP
                ).ifPresent(storage -> storage.receiveEnergy(5, false));
            }

            return storedData;
        }
    };

    private static final int DEFAULT_POTION_DURATION = 200;

    private static final List<Birthday> birthdays = new ArrayList<>();

    static {
        birthdays.add(new Birthday(3, 10, "Binnie"));
    }

    private String fx;
    private final boolean combinable;
    private final boolean dominant;
    private final String uid;

    ExtraBeesEffect() {
        this.fx = "";
        this.uid = this.toString().toLowerCase();
        this.combinable = false;
        this.dominant = true;
    }

    protected void addPotionEffect(
            IBeeGenome genome,
            IBeeHousing housing,
            Level level,
            MobEffect effect
    ) {
        addPotionEffect(
                genome,
                housing,
                level,
                effect,
                DEFAULT_POTION_DURATION
        );
    }

    protected void addPotionEffect(
            IBeeGenome genome,
            IBeeHousing housing,
            Level level,
            MobEffect effect,
            int duration
    ) {
        for (Player player :
                this.getEntities(Player.class, genome, housing)) {

            if (level.random.nextInt(4) < wearsItems(player)) {
                continue;
            }

            player.addEffect(new MobEffectInstance(effect, duration));
        }
    }

    protected void placeMob(
            Level level,
            BlockPos position,
            String mobName
    ) {
        if (level.random.nextInt(200) < 2) {
            this.spawnMob(
                    level,
                    position,
                    ResourceLocation.tryParse(mobName)
            );
        }
    }

    public static void doInit() {
        ExtraBeesEffect.BLINDNESS.setFX("blindness");
        ExtraBeesEffect.FOOD.setFX("food");
        ExtraBeesEffect.GRAVITY.setFX("gravity");
        ExtraBeesEffect.THIEF.setFX("gravity");
        ExtraBeesEffect.TELEPORT.setFX("gravity");
        ExtraBeesEffect.LIGHTNING.setFX("lightning");
        ExtraBeesEffect.METEOR.setFX("meteor");
        ExtraBeesEffect.RADIOACTIVE.setFX("radioactive");
        ExtraBeesEffect.WATER.setFX("water");
        ExtraBeesEffect.WITHER.setFX("wither");

        for (ExtraBeesEffect effect : values()) {
            effect.register();
        }
    }

    public static void doAcid(Level level, BlockPos position) {
        BlockState blockState = level.getBlockState(position);
        Block block = blockState.getBlock();

        if (block == Blocks.COBBLESTONE || block == Blocks.STONE) {
            level.setBlock(position, Blocks.GRAVEL.defaultBlockState(), 3);
        } else if (block == Blocks.DIRT || block == Blocks.GRASS_BLOCK) {
            level.setBlock(position, Blocks.SAND.defaultBlockState(), 3);
        }
    }

    private static void applyBonemeal(Level level, BlockPos position) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        BlockState state = level.getBlockState(position);

        if (state.getBlock() instanceof BonemealableBlock bonemealable
                && bonemealable.isValidBonemealTarget(level, position, state)
                && bonemealable.isBonemealSuccess(
                        level,
                        level.random,
                        position,
                        state
                )) {

            bonemealable.performBonemeal(
                    serverLevel,
                    level.random,
                    position,
                    state
            );

            serverLevel.levelEvent(1505, position, 0);
        }
    }

    public static int wearsItems(Player player) {
        return BeeManager.armorApiaristHelper.wearsItems(player, "", false);
    }

    public void register() {
        AlleleManager.alleleRegistry.registerAllele(this);
    }

    @Override
    public boolean isCombinable() {
        return this.combinable;
    }

    @Override
    public IEffectData validateStorage(IEffectData storedData) {
        return storedData;
    }

    @Override
    public String getName() {
        return Translator.translateToLocal(
                ModId.EXTRA_BEES.getDomain()
                        + ".effect."
                        + this.name().toLowerCase()
                        + ".name"
        );
    }

    @Override
    public boolean isDominant() {
        return this.dominant;
    }

    public void spawnMob(
            Level level,
            BlockPos position,
            ResourceLocation name
    ) {
        if (name == null || !this.anyPlayerInRange(level, position, 16)) {
            return;
        }

        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        double particleX = position.getX() + level.random.nextFloat();
        double particleY = position.getY() + level.random.nextFloat();
        double particleZ = position.getZ() + level.random.nextFloat();

        serverLevel.sendParticles(
                ParticleTypes.SMOKE,
                particleX,
                particleY,
                particleZ,
                1,
                0.0D,
                0.0D,
                0.0D,
                0.0D
        );

        serverLevel.sendParticles(
                ParticleTypes.FLAME,
                particleX,
                particleY,
                particleZ,
                1,
                0.0D,
                0.0D,
                0.0D,
                0.0D
        );

        EntityType<?> entityType =
                BuiltInRegistries.ENTITY_TYPE.get(name);

        Entity createdEntity = entityType.create(level);

        if (!(createdEntity instanceof Mob entity)) {
            return;
        }

        AABB area = new AABB(position).inflate(8.0D, 4.0D, 8.0D);

        long nearbyEntityCount = level.getEntitiesOfClass(
                Mob.class,
                area,
                nearby -> nearby.getType() == entity.getType()
        ).size();

        if (nearbyEntityCount >= 6) {
            return;
        }

        double posX = position.getX()
                + (level.random.nextDouble() - level.random.nextDouble()) * 4.0D;

        double posY = position.getY() + level.random.nextInt(3) - 1;

        double posZ = position.getZ()
                + (level.random.nextDouble() - level.random.nextDouble()) * 4.0D;

        entity.moveTo(
                posX,
                posY,
                posZ,
                level.random.nextFloat() * 360.0F,
                0.0F
        );

        if (entity.checkSpawnRules(level, MobSpawnType.NATURAL)
                && entity.checkSpawnObstruction(level)) {

            level.addFreshEntity(entity);
            serverLevel.levelEvent(2004, position, 0);
            entity.spawnAnim();
        }
    }

    private boolean anyPlayerInRange(
            Level level,
            BlockPos position,
            int distance
    ) {
        return level.getNearestPlayer(
                position.getX() + 0.5D,
                position.getY() + 0.5D,
                position.getZ() + 0.5D,
                distance,
                false
        ) != null;
    }

    @Override
    public String getUID() {
        return "extrabees.effect." + this.uid;
    }

    protected abstract IEffectData doEffect(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing,
            Level level,
            BlockPos position
    );

    @Override
    public IEffectData doEffect(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        Level level = housing.getWorldObj();
        BlockPos coordinates = housing.getCoordinates();

        Vec3i area = this.getModifiedArea(genome, housing);

        int offsetX = 1 + area.getX() / 2;
        int offsetY = 1 + area.getY() / 2;
        int offsetZ = 1 + area.getZ() / 2;

        int xPos = coordinates.getX()
                - offsetX
                + level.random.nextInt(2 * offsetX + 1);

        int yPos = coordinates.getY()
                - offsetY
                + level.random.nextInt(2 * offsetY + 1);

        int zPos = coordinates.getZ()
                - offsetZ
                + level.random.nextInt(2 * offsetZ + 1);

        BlockPos position = new BlockPos(xPos, yPos, zPos);

        if (level.isLoaded(position)) {
            doEffect(genome, storedData, housing, level, position);
        }

        return storedData;
    }

    protected Vec3i getModifiedArea(
            IBeeGenome genome,
            IBeeHousing housing
    ) {
        return AlleleEffect.getModifiedArea(genome, housing);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public IEffectData doFX(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        IBeekeepingLogic beekeepingLogic = housing.getBeekeepingLogic();
        List<BlockPos> flowerPositions = beekeepingLogic.getFlowerPositions();

        ParticleRender.addBeeHiveFX(housing, genome, flowerPositions);

        return storedData;
    }

    private void setFX(String string) {
        this.fx = "particles/" + string;
    }

    public <T extends Entity> List<T> getEntities(
            Class<T> entityClass,
            IBeeGenome genome,
            IBeeHousing housing
    ) {
        return AlleleEffect.getEntitiesInRange(
                genome,
                housing,
                entityClass
        );
    }

    @Override
    public String getUnlocalizedName() {
        return this.getUID();
    }

    public static class Birthday {

        private final int month;
        private final int date;
        private final String name;

        private Birthday(
                int month,
                int date,
                String name
        ) {
            this.month = month;
            this.date = date + 1;
            this.name = name;
        }

        public boolean isToday() {
            Calendar calendar = Calendar.getInstance();

            return calendar.get(Calendar.DATE) == this.date
                    && calendar.get(Calendar.MONTH) == this.month;
        }

        public String getName() {
            return this.name;
        }
    }
}
