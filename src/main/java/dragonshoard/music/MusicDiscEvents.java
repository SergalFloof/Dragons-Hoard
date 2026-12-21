package dragonshoard.music;

import dragonshoard.config.MusicDiscConfig;
import dragonshoard.music.DiscCatalog.DiscEntry;
import dragonshoard.music.DiscCatalog.DropRule;
import dragonshoard.registry.ItemReg;
import dragonshoard.registry.MusicDiscModule;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.RecordItem;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public final class MusicDiscEvents {

    @SubscribeEvent
    public void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) {
            return;
        }

        Entity victim = event.getEntity();

        if (MusicDiscConfig.CREEPERS_DROP_CUSTOM_DISCS.get()
                && victim instanceof Creeper
                && event.getSource().getEntity() instanceof AbstractSkeleton) {

            List<Item> customPool = new ArrayList<>();
            for (var regObj : ItemReg.getDiscs()) {
                if (regObj.isPresent()) {
                    customPool.add(regObj.get());
                }
            }

            if (!customPool.isEmpty()) {
                for (ItemEntity drop : event.getDrops()) {
                    if (drop.getItem().getItem() instanceof RecordItem) {
                        if (level.random.nextBoolean()) {
                            Item chosen = customPool.get(level.random.nextInt(customPool.size()));
                            drop.setItem(new ItemStack(chosen));
                        }
                        break;
                    }
                }
            }
        }

        if (!MusicDiscConfig.ENABLE_CUSTOM_MOB_DROPS.get()) {
            return;
        }

        ResourceLocation entityId = ForgeRegistries.ENTITY_TYPES.getKey(victim.getType());
        if (entityId == null) {
            return;
        }

        String fullId = entityId.toString();
        String pathId = entityId.getPath();

        for (DiscEntry entry : MusicDiscModule.entries) {
            int totalChance = 0;
            for (DropRule rule : entry.drops()) {
                if (rule.entityId().equalsIgnoreCase("all")
                        || rule.entityId().equals(fullId)
                        || rule.entityId().equals(pathId)) {
                    totalChance += rule.chancePercent();
                }
            }

            if (totalChance > 0 && level.random.nextInt(100) + 1 <= Math.min(totalChance, 100)) {

                var discObj = ItemReg.getDisc(entry.registrySlug());
                if (discObj != null && discObj.isPresent()) {
                    event.getDrops().add(new ItemEntity(
                            level,
                            victim.getX(),
                            victim.getY(),
                            victim.getZ(),
                            new ItemStack(discObj.get())
                    ));
                }
            }
        }
    }
}
