package dragonshoard.core.fake;

import com.mojang.authlib.GameProfile;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraftforge.common.util.FakePlayer;

public class FakePlayerBC extends FakePlayer {

    public FakePlayerBC(ServerLevel world, GameProfile name) {
        super(world, name);
    }

    @Override
    public void openTextEdit(SignBlockEntity sign, boolean front) {
        // Fake players must not open sign editing screens.
    }
}