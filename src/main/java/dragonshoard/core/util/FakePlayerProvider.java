
package dragonshoard.core.util;



import com.mojang.authlib.GameProfile;

import dragonshoard.api.core.BCLog;
import dragonshoard.api.core.IFakePlayerProvider;
import dragonshoard.core.fake.FakePlayerBC;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public enum FakePlayerProvider implements IFakePlayerProvider {
    INSTANCE;

    private final Map<GameProfile, FakePlayerBC> players;

    @Deprecated
    public static final GameProfile NULL_PROFILE;

    static {
        UUID id = UUID.nameUUIDFromBytes(
                "buildcraft.core".getBytes(StandardCharsets.UTF_8)
        );
        NULL_PROFILE = new GameProfile(id, "[BuildCraft]");
    }

    FakePlayerProvider() {
        this.players = new HashMap<>();
    }

    @Deprecated
    @Override
    public FakePlayerBC getBuildCraftPlayer(ServerLevel level) {
        return getFakePlayer(level, NULL_PROFILE, BlockPos.ZERO);
    }

    @Override
    public FakePlayerBC getFakePlayer(ServerLevel level, GameProfile profile) {
        return getFakePlayer(level, profile, BlockPos.ZERO);
    }

    @Override
    public FakePlayerBC getFakePlayer(
            ServerLevel level,
            GameProfile profile,
            BlockPos pos
    ) {
        if (profile == null) {
            BCLog.logger.warn(
                    "[lib.fake] Null GameProfile! This is a bug!",
                    new IllegalArgumentException()
            );
            profile = NULL_PROFILE;
        }

        FakePlayerBC player = players.get(profile);

        if (player == null || player.level() != level) {
            player = new FakePlayerBC(level, profile);
            players.put(profile, player);
        }

        player.setPos(pos.getX(), pos.getY(), pos.getZ());

        return player;
    }

    public void unloadWorld(ServerLevel level) {
        players.values().removeIf(player -> player.level() == level);
    }
}
