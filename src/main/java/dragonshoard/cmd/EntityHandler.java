package dragonshoard.cmd;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.config.CMDConfig;
import dragonshoard.datagen.DiscManager.DiscDefinition;
import dragonshoard.registry.CMD;
import dragonshoard.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class EntityHandler {


private static final List<Item> VANILLA_RECORDS = List.of(
        Items.MUSIC_DISC_13,
        Items.MUSIC_DISC_CAT,
        Items.MUSIC_DISC_BLOCKS,
        Items.MUSIC_DISC_CHIRP,
        Items.MUSIC_DISC_FAR,
        Items.MUSIC_DISC_MALL,
        Items.MUSIC_DISC_MELLOHI,
        Items.MUSIC_DISC_STAL,
        Items.MUSIC_DISC_STRAD,
        Items.MUSIC_DISC_WARD,
        Items.MUSIC_DISC_11,
        Items.MUSIC_DISC_WAIT
);

private static Item getRandomRecord(ServerLevel level) {
    List<Item> records = new ArrayList<>(VANILLA_RECORDS);

    for (DiscDefinition definition : CMD.discDefinitions) {
        var registeredDisc = ModItems.getDisc(definition.getName());

        if (registeredDisc != null && registeredDisc.isPresent()) {
            records.add(registeredDisc.get());
        }
    }

    return records.get(level.random.nextInt(records.size()));
}

@SubscribeEvent
public void onEntityJoinLevel(EntityJoinLevelEvent event) {
    if (!(event.getLevel() instanceof ServerLevel level)
            || !CMDConfig.CREEPERS_DROP_DISCS_WHEN_SHOT_BY_SKELETONS.get()
            || !(event.getEntity() instanceof ItemEntity droppedItem)) {
        return;
    }

    ItemStack stack = droppedItem.getItem();

    if (stack.isEmpty() || !VANILLA_RECORDS.contains(stack.getItem())) {
        return;
    }

    List<Creeper> nearbyCreepers = level.getEntitiesOfClass(
            Creeper.class,
            droppedItem.getBoundingBox().inflate(2.0D)
    );

    for (Creeper creeper : nearbyCreepers) {
        if (creeper.getHealth() <= 0.0F) {
            droppedItem.setItem(new ItemStack(getRandomRecord(level)));
            return;
        }
    }
}


}
