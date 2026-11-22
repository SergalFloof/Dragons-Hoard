package dragonshoard.forestry.core.utils;

import java.util.UUID;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import net.minecraftforge.common.util.FakePlayerFactory;

public abstract class PlayerUtil {

	// TODO: Replace EMPTY_UUID with nullable UUID handling in owner serialization.
    private static final UUID EMPTY_UUID = new UUID(0, 0);

    public static boolean isSameGameProfile(GameProfile player1, GameProfile player2) {
        UUID id1 = player1.getId();
        UUID id2 = player2.getId();

        if (id1 != null && id2 != null
                && !id1.equals(EMPTY_UUID)
                && !id2.equals(EMPTY_UUID)) {
            return id1.equals(id2);
        }

        return player1.getName() != null
                && player1.getName().equals(player2.getName());
    }

    public static String getOwnerName(@Nullable GameProfile profile) {
        if (profile == null) {
            return Translator.translateToLocal("for.gui.derelict");
        }

        return profile.getName();
    }

    /**
     * Gets a player for the given level and profile.
     * If the player is not in the level, returns a FakePlayer on the server.
     * Do not store references to the returned player.
     */
    @Nullable
    public static Player getPlayer(Level level, @Nullable GameProfile profile) {
        if (profile == null || profile.getName() == null) {
            if (level instanceof ServerLevel serverLevel) {
                return FakePlayerFactory.getMinecraft(serverLevel);
            }
            return null;
        }

        Player player = null;

        UUID profileId = profile.getId();
        if (profileId != null && !profileId.equals(EMPTY_UUID)) {
            player = level.getPlayerByUUID(profileId);
        }

        if (player == null) {
            player = level.players().stream()
                    .filter(candidate -> profile.getName().equals(candidate.getName().getString()))
                    .findFirst()
                    .orElse(null);
        }

        if (player == null && level instanceof ServerLevel serverLevel) {
            player = FakePlayerFactory.get(serverLevel, profile);
        }

        return player;
    }

    /**
     * Gets a fake player for the given level and profile.
     * Do not store references to the returned player.
     */
    @Nullable
    public static Player getFakePlayer(Level level, @Nullable GameProfile profile) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return null;
        }

        if (profile == null || profile.getName() == null) {
            return FakePlayerFactory.getMinecraft(serverLevel);
        }

        return FakePlayerFactory.get(serverLevel, profile);
    }

    public static void writeGameProfile(CompoundTag tagCompound, GameProfile profile) {
        if (profile.getName() != null && !profile.getName().isEmpty()) {
            tagCompound.putString("Name", profile.getName());
        }

        if (profile.getId() != null) {
            tagCompound.putString("Id", profile.getId().toString());
        }
    }

    @Nullable
    public static GameProfile readGameProfileFromNBT(CompoundTag compound) {
        return NbtUtils.readGameProfile(compound);
    }
}