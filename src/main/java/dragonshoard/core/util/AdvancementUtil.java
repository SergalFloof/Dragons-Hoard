
package dragonshoard.core.util;

import dragonshoard.api.core.BCLog;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.advancements.Advancement;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.server.ServerLifecycleHooks;

public class AdvancementUtil {

    private static final Set<ResourceLocation> UNKNOWN_ADVANCEMENTS = new HashSet<>();

    public static void unlockAdvancement(ServerPlayer player, ResourceLocation advancementName) {
        MinecraftServer server = player.getServer();

        if (server == null) {
            return;
        }

        Advancement advancement = server.getAdvancements().getAdvancement(advancementName);

        if (advancement != null) {
            player.getAdvancements().award(advancement, "code_trigger");
        } else if (UNKNOWN_ADVANCEMENTS.add(advancementName)) {
            BCLog.logger.warn(
                "[lib.advancement] Attempted to trigger undefined advancement: " + advancementName
            );
        }
    }

    public static boolean unlockAdvancement(UUID playerId, ResourceLocation advancementName) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();

        if (server == null) {
            return false;
        }

        ServerPlayer player = server.getPlayerList().getPlayer(playerId);

        if (player != null) {
            unlockAdvancement(player, advancementName);
            return true;
        }

        return false;
    }
}
