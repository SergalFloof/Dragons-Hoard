package dragonshoard.arboretum.core.utils;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

import dragonshoard.core.util.Translator;

public abstract class PlayerUtil {

    public static String getOwnerName(@Nullable GameProfile profile) {
        if (profile == null) {
            return Translator.translateToLocal("for.gui.derelict");
        }

        return profile.getName();
    }
}