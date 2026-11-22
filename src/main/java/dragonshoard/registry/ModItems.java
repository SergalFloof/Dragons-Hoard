
package dragonshoard.registry;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dragonshoard.DragonsHoard;
import dragonshoard.music.cmd.ItemCustomRecord;
import dragonshoard.music.datagen.DiscManager.DiscDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(
                    ForgeRegistries.ITEMS,
                    DragonsHoard.MOD_ID
            );

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(
                    ForgeRegistries.SOUND_EVENTS,
                    DragonsHoard.MOD_ID
            );

    private static final Map<String, RegistryObject<Item>> DISCS =
            new LinkedHashMap<>();

    private ModItems() {
    }

    public static void registerDiscs(List<DiscDefinition> definitions) {
        for (DiscDefinition definition : definitions) {
            String name = definition.getName();
            String encodedName = ItemCustomRecord.encodeName(name);

            ResourceLocation soundId =
                    new ResourceLocation(
                            DragonsHoard.MOD_ID,
                            encodedName
                    );

            RegistryObject<SoundEvent> sound = SOUND_EVENTS.register(
                    encodedName,
                    () -> SoundEvent.createVariableRangeEvent(soundId)
            );

            RegistryObject<Item> disc = ITEMS.register(
                    encodedName,
                    () -> new ItemCustomRecord(
                            name,
                            sound,
                            songLengthInTicks(definition)
                    )
            );

            DISCS.put(name, disc);
        }
    }

    private static int songLengthInTicks(DiscDefinition definition) {
        // Temporary default: 3 minutes at 20 game ticks per second.
        return 20 * 60 * 3;
    }

    public static void register(IEventBus modEventBus) {
        SOUND_EVENTS.register(modEventBus);
        ITEMS.register(modEventBus);
    }

    public static RegistryObject<Item> getDisc(String name) {
        return DISCS.get(name);
    }

    public static List<RegistryObject<Item>> getDiscs() {
        return List.copyOf(DISCS.values());
    }
}