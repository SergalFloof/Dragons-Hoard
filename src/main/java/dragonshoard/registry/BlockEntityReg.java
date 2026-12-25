
package dragonshoard.registry;

import dragonshoard.DragonsHoard;
import dragonshoard.core.tile.TileMarkerPath;
import dragonshoard.core.tile.TileMarkerVolume;
import dragonshoard.misc.chunkloader.tile.TileChunkLoader;
import dragonshoard.misc.pipes.tile.TilePipeHolder;
import dragonshoard.misc.pump.tile.TilePump;
import dragonshoard.misc.quarry.tile.TileQuarry;
import dragonshoard.misc.tank.tile.TileTank;
import dragonshoard.pistons.util.MultiPistonBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class BlockEntityReg {

	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(
					ForgeRegistries.BLOCK_ENTITY_TYPES,
					DragonsHoard.MOD_ID
					);

	// Moving piston block entity

	public static final RegistryObject<BlockEntityType<MultiPistonBlockEntity>>
	PISTONS = BLOCK_ENTITIES.register(
			"pistons",
			() -> BlockEntityType.Builder.of(
					MultiPistonBlockEntity::new,
					BlockReg.MOVING_BLOCK.get()
					).build(null)
			);

	public static final RegistryObject<BlockEntityType<TileChunkLoader>>
	CHUNK_LOADER = BLOCK_ENTITIES.register(
			"chunk_loader",
			() -> BlockEntityType.Builder.of(
					TileChunkLoader::new,
					BlockReg.CHUNK_LOADER.get()
					).build(null)
			);

	// Tank, Pump, Quarry

	public static final RegistryObject<BlockEntityType<TileTank>> TANK =
			BLOCK_ENTITIES.register(
					"tank",
					() -> createType(
							(pos, state) -> new TileTank(
									BlockEntityReg.TANK.get(),
									pos,
									state
									),
							BlockReg.TANK.get()
							)
					);
	
	public static final RegistryObject<BlockEntityType<TilePump>> PUMP =
	        BLOCK_ENTITIES.register(
	                "pump",
	                () -> createType(
	                        (pos, state) -> new TilePump(
	                                BlockEntityReg.PUMP.get(),
	                                pos,
	                                state
	                        ),
	                        BlockReg.PUMP.get()
	                )
	        );
	
	public static final RegistryObject<BlockEntityType<TileQuarry>> QUARRY =
	        BLOCK_ENTITIES.register(
	                "quarry",
	                () -> createType(
	                        (pos, state) -> new TileQuarry(
	                                BlockEntityReg.QUARRY.get(),
	                                pos,
	                                state
	                        ),
	                        BlockReg.QUARRY.get()
	                )
	        );
	
	// Pipe holder

	public static final RegistryObject<BlockEntityType<TilePipeHolder>>
	PIPE_HOLDER = BLOCK_ENTITIES.register(
	        "pipe_holder",
	        () -> createType(
	                TilePipeHolder::new,
	                BlockReg.PIPE_HOLDER.get()
	        )
	);

	// Core marker block entities

	public static final RegistryObject<BlockEntityType<TileMarkerVolume>>
	MARKER_VOLUME = BLOCK_ENTITIES.register(
			"marker_volume",
			() -> createType(
					(pos, state) -> new TileMarkerVolume(
							BlockEntityReg.MARKER_VOLUME.get(),
							pos,
							state
							),
					BlockReg.MARKER_VOLUME.get()
					)
			);

	public static final RegistryObject<BlockEntityType<TileMarkerPath>>
	MARKER_PATH = BLOCK_ENTITIES.register(
			"marker_path",
			() -> createType(
					(pos, state) -> new TileMarkerPath(
							BlockEntityReg.MARKER_PATH.get(),
							pos,
							state
							),
					BlockReg.MARKER_PATH.get()
					)
			);

	private BlockEntityReg() {
	}

	public static void register(IEventBus modEventBus) {
		BLOCK_ENTITIES.register(modEventBus);
	}

	private static <T extends BlockEntity>
	BlockEntityType<T> createType(
			BlockEntityType.BlockEntitySupplier<T> factory,
			Block block
			) {
		return BlockEntityType.Builder.of(factory, block).build(null);
	}
}
