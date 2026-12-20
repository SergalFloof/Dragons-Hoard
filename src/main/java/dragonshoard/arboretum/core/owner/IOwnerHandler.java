package dragonshoard.arboretum.core.owner;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

public interface IOwnerHandler {
	@Nullable
	GameProfile getOwner();

	void setOwner(GameProfile owner);
}
