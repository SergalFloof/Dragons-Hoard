package dragonshoard.arboretum.core.owner;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

public class FakeOwnerHandler implements IOwnerHandler {
	@Nullable
	private static FakeOwnerHandler instance;

	public static FakeOwnerHandler getInstance() {
		if (instance == null) {
			instance = new FakeOwnerHandler();
		}
		return instance;
	}

	private FakeOwnerHandler() {

	}

	@Override
	public GameProfile getOwner() {
		return null;
	}

	@Override
	public void setOwner(GameProfile owner) {

	}
}
