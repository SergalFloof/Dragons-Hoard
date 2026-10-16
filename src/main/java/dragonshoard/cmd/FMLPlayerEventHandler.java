package dragonshoard.cmd;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.datagen.DiscManager.DiscDefinition;
import dragonshoard.registry.CMD;
import net.minecraft.server.level.ServerPlayer;

import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class FMLPlayerEventHandler {

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onPlayerLoggedInFirst(
            PlayerEvent.PlayerLoggedInEvent event) {

        if (event.getEntity().level().isClientSide()) {
            RecipeDiscs.allowSingleplayerRecipes = true;
            RecipeDiscs.serverRecipes.clear();
        }
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public void onPlayerLoggedIn(
            PlayerEvent.PlayerLoggedInEvent event) {

        if (!(event.getEntity() instanceof ServerPlayer serverPlayer)) {
            return;
        }

        List<String> discNames = new ArrayList<>();
        List<List<String>> allLines = new ArrayList<>();

        for (DiscDefinition definition : CMD.discDefinitions) {
            discNames.add(definition.getName());
            allLines.add(definition.getConfigLines());
        }

        ModNetwork.CHANNEL.send(
                net.minecraftforge.network.PacketDistributor.PLAYER
                        .with(() -> serverPlayer),
                new PacketRecordCraft(discNames, allLines)
        );
    }
}