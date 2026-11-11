
package dragonshoard.forestry.apiculture.genetics.alleles;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.genetics.IEffectData;
import dragonshoard.forestry.core.utils.EntityUtil;
import dragonshoard.forestry.core.utils.ItemStackUtil;

public class AlleleEffectResurrection extends AlleleEffectThrottled {

    public static class Resurrectable {

        public final ItemStack res;
        public final EntityType<? extends Mob> risen;
        public final Optional<Consumer<Mob>> risenTransformer;

        public Resurrectable(
                ItemStack res,
                EntityType<? extends Mob> risen
        ) {
            this.res = res;
            this.risen = risen;
            this.risenTransformer = Optional.empty();
        }

        public <E extends Mob> Resurrectable(
                ItemStack res,
                EntityType<E> risen,
                Consumer<E> risenTransformer
        ) {
            this.res = res;
            this.risen = risen;
            this.risenTransformer = Optional.of(
                    entity -> risenTransformer.accept((E) entity)
            );
        }
    }

    public static List<Resurrectable> getReanimationList() {
        List<Resurrectable> list = new ArrayList<>();

        list.add(new Resurrectable(new ItemStack(Items.BONE), EntityType.SKELETON));
        list.add(new Resurrectable(new ItemStack(Items.ARROW), EntityType.SKELETON));
        list.add(new Resurrectable(new ItemStack(Items.ROTTEN_FLESH), EntityType.ZOMBIE));
        list.add(new Resurrectable(new ItemStack(Items.BLAZE_ROD), EntityType.BLAZE));

        return list;
    }

    public static List<Resurrectable> getResurrectionList() {
        List<Resurrectable> list = new ArrayList<>();

        list.add(new Resurrectable(new ItemStack(Items.GUNPOWDER), EntityType.CREEPER));
        list.add(new Resurrectable(new ItemStack(Items.ENDER_PEARL), EntityType.ENDERMAN));
        list.add(new Resurrectable(new ItemStack(Items.STRING), EntityType.SPIDER));
        list.add(new Resurrectable(new ItemStack(Items.SPIDER_EYE), EntityType.SPIDER));
        list.add(new Resurrectable(new ItemStack(Items.STRING), EntityType.CAVE_SPIDER));
        list.add(new Resurrectable(new ItemStack(Items.SPIDER_EYE), EntityType.CAVE_SPIDER));
        list.add(new Resurrectable(new ItemStack(Items.GHAST_TEAR), EntityType.GHAST));

        list.add(new Resurrectable(
                new ItemStack(Blocks.DRAGON_EGG),
                EntityType.ENDER_DRAGON,
                dragon -> dragon.getPhaseManager().setPhase(
                        EnderDragonPhase.HOLDING_PATTERN
                )
        ));

        return list;
    }

    private final List<Resurrectable> resurrectables;

    public AlleleEffectResurrection(
            String name,
            List<Resurrectable> resurrectables
    ) {
        super(name, true, 40, true, true);
        this.resurrectables = resurrectables;
    }

    @Override
    public IEffectData doEffectThrottled(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        List<ItemEntity> entities = getEntitiesInRange(
                genome,
                housing,
                ItemEntity.class
        );

        if (entities.isEmpty()) {
            return storedData;
        }

        Collections.shuffle(resurrectables);

        for (ItemEntity entity : entities) {
            if (resurrectEntity(entity)) {
                break;
            }
        }

        return storedData;
    }

    private boolean resurrectEntity(ItemEntity entity) {
        if (entity.isRemoved()) {
            return false;
        }

        ItemStack contained = entity.getItem();

        for (Resurrectable entry : resurrectables) {
            if (ItemStackUtil.isIdenticalItem(entry.res, contained)) {
                Mob spawnedEntity = EntityUtil.spawnEntity(
                        entity.level(),
                        entry.risen,
                        entity.getX(),
                        entity.getY(),
                        entity.getZ()
                );

                if (spawnedEntity == null) {
                    return false;
                }

                entry.risenTransformer.ifPresent(
                        transformer -> transformer.accept(spawnedEntity)
                );

                contained.shrink(1);

                if (contained.isEmpty()) {
                    entity.discard();
                }

                return true;
            }
        }

        return false;
    }
}
