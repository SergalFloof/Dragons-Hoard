package dragonshoard.api.core;

import com.mojang.authlib.GameProfile;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.util.FakePlayer;

public interface IFakePlayerProvider {

    @Deprecated
    FakePlayer getBuildCraftPlayer(ServerLevel level);

    FakePlayer getFakePlayer(ServerLevel level, GameProfile gameProfile);

    FakePlayer getFakePlayer(
            ServerLevel level,
            GameProfile gameProfile,
            BlockPos blockPos
    );
}