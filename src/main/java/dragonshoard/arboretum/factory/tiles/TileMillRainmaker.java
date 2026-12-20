package dragonshoard.arboretum.factory.tiles;


import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.inventory.AbstractContainerMenu;
import dragonshoard.arboretum.api.fuels.FuelManager;
import dragonshoard.arboretum.api.fuels.RainSubstrate;
import dragonshoard.arboretum.core.render.ParticleRender;
import dragonshoard.arboretum.core.tiles.TileMill;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import net.minecraft.server.level.ServerLevel;

public class TileMillRainmaker extends TileMill {

	private int duration;
	private boolean reverse;

	public TileMillRainmaker(
			BlockEntityType<?> type,
			BlockPos pos,
			BlockState state
	) {
		super(type, pos, state);

		speed = 0.01F;
	}

	@Override
	public AbstractContainerScreen<?> getGui(Player player, int data) {
		return null;
	}

	@Override
	public AbstractContainerMenu getContainer(Player player, int data) {
		return null;
	}

	@Override
	public void openGui(Player player, ItemStack heldItem) {
		if (level == null || level.isClientSide) {
			return;
		}

		if (heldItem.isEmpty()) {
			return;
		}

		if (charge == 0 && FuelManager.rainSubstrate != null) {
			RainSubstrate substrate =
					FuelManager.rainSubstrate.get(heldItem);

			if (substrate != null
					&& ItemStack.isSameItem(substrate.getItem(), heldItem)) {
				addCharge(substrate);
				heldItem.shrink(1);
			}
		}

		sendNetworkUpdate();
	}

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);

		tag.putInt("Charge", charge);
		tag.putFloat("Progress", progress);
		tag.putInt("Stage", stage);
		tag.putInt("Duration", duration);
		tag.putBoolean("Reverse", reverse);
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);

		charge = tag.getInt("Charge");
		progress = tag.getFloat("Progress");
		stage = tag.getInt("Stage");
		duration = tag.getInt("Duration");
		reverse = tag.getBoolean("Reverse");
	}

	public void addCharge(RainSubstrate substrate) {
		charge = 1;
		speed = substrate.getSpeed();
		duration = substrate.getDuration();
		reverse = substrate.isReverse();

		sendNetworkUpdate();
	}

	@Override
	public void activate() {
		if (level == null) {
			return;
		}

		if (level.isClientSide) {
			BlockPos pos = getBlockPos();

			level.playSound(
					null,
					pos,
					SoundEvents.LIGHTNING_BOLT_THUNDER,
					SoundSource.WEATHER,
					10000.0F,
					0.8F + level.random.nextFloat() * 0.2F
			);

			float x = pos.getX() + 0.5F;
			float y = pos.getY()
					+ level.random.nextFloat() * 6.0F / 16.0F;
			float z = pos.getZ() + 0.5F;
			float offset = 0.52F;
			float randomOffset =
					level.random.nextFloat() * 0.6F - 0.3F;

			ParticleRender.addEntityExplodeFX(
					level,
					x - offset,
					y,
					z + randomOffset
			);

			ParticleRender.addEntityExplodeFX(
					level,
					x + offset,
					y,
					z + randomOffset
			);

			ParticleRender.addEntityExplodeFX(
					level,
					x + randomOffset,
					y,
					z - offset
			);

			ParticleRender.addEntityExplodeFX(
					level,
					x + randomOffset,
					y,
					z + offset
			);
		} else if (level instanceof ServerLevel serverLevel) {
			if (reverse) {
				serverLevel.setWeatherParameters(
						0,
						0,
						false,
						false
				);
			} else {
				serverLevel.setWeatherParameters(
						0,
						duration,
						true,
						false
				);
			}

			charge = 0;
			duration = 0;
			reverse = false;

			sendNetworkUpdate();
		}
	}
}
