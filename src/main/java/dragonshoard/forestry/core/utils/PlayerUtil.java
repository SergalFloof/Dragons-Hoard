package dragonshoard.forestry.core.utils;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

public abstract class PlayerUtil {

    public static String getOwnerName(@Nullable GameProfile profile) {
        if (profile == null) {
            return Translator.translateToLocal("for.gui.derelict");
        }

        return profile.getName();
    }
}