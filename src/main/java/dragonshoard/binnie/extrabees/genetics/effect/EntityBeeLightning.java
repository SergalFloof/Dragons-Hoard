
package dragonshoard.binnie.extrabees.genetics.effect;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.AABB;

import net.minecraftforge.event.ForgeEventFactory;

import net.minecraft.client.multiplayer.ClientLevel;

import java.util.List;

public class EntityBeeLightning extends LightningBolt {

    private int lightningState;
    private int boltLivingTime;

    public EntityBeeLightning(final Level level) {
        super(EntityType.LIGHTNING_BOLT, level);
        this.setVisualOnly(true);
    }

    public EntityBeeLightning(
            final Level level,
            final double x,
            final double y,
            final double z
    ) {
        super(EntityType.LIGHTNING_BOLT, level);

        this.setPos(x, y, z);
        this.lightningState = 2;
        this.boltLivingTime = this.random.nextInt(3) + 1;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.lightningState == 2) {
            float thunderPitch =
                    0.8F + this.random.nextFloat() * 0.2F;

            float impactPitch =
                    0.5F + this.random.nextFloat() * 0.2F;

            if (this.level().isClientSide) {
                this.level().playLocalSound(
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        SoundEvents.LIGHTNING_BOLT_THUNDER,
                        SoundSource.WEATHER,
                        10000.0F,
                        thunderPitch,
                        false
                );

                this.level().playLocalSound(
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        SoundEvents.LIGHTNING_BOLT_IMPACT,
                        SoundSource.WEATHER,
                        2.0F,
                        impactPitch,
                        false
                );
            } else {
                this.level().playSound(
                        null,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        SoundEvents.LIGHTNING_BOLT_THUNDER,
                        SoundSource.WEATHER,
                        10000.0F,
                        thunderPitch
                );

                this.level().playSound(
                        null,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        SoundEvents.LIGHTNING_BOLT_IMPACT,
                        SoundSource.WEATHER,
                        2.0F,
                        impactPitch
                );
            }
        }

        --this.lightningState;

        if (this.lightningState < 0) {
            if (this.boltLivingTime == 0) {
                this.remove(RemovalReason.DISCARDED);
            } else if (this.lightningState < -this.random.nextInt(10)) {
                --this.boltLivingTime;
                this.lightningState = 1;
                this.seed = this.random.nextLong();

                BlockPos pos = BlockPos.containing(
                        this.getX(),
                        this.getY(),
                        this.getZ()
                );

                if (!this.level().isClientSide
                        && this.level().getGameRules().getBoolean(
                                GameRules.RULE_DOFIRETICK
                        )
                        && this.level().hasChunksAt(
                                pos.offset(-10, -10, -10),
                                pos.offset(10, 10, 10)
                        )) {

                    BlockState fireState =
                            BaseFireBlock.getState(this.level(), pos);

                    if (this.level().isEmptyBlock(pos)
                            && fireState.canSurvive(this.level(), pos)) {
                        this.level().setBlock(pos, fireState, 3);
                    }
                }
            }
        }

        if (this.lightningState >= 0) {
            if (this.level().isClientSide) {
                ((ClientLevel) this.level()).setSkyFlashTime(2);
            } else if (this.level() instanceof ServerLevel serverLevel) {
                double radius = 3.0D;

                AABB area = new AABB(
                        this.getX() - radius,
                        this.getY() - radius,
                        this.getZ() - radius,
                        this.getX() + radius,
                        this.getY() + 6.0D + radius,
                        this.getZ() + radius
                );

                List<Entity> entities =
                        this.level().getEntities(this, area);

                for (Entity entity : entities) {
                    if (!ForgeEventFactory.onEntityStruckByLightning(
                            entity,
                            this
                    )) {
                        entity.thunderHit(serverLevel, this);
                    }
                }
            }
        }
    }
}
