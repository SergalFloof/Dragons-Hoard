
package dragonshoard.api.properties;

import java.util.Map;

import com.google.common.collect.Maps;

import dragonshoard.api.enums.EnumDecoratedBlock;
import dragonshoard.api.enums.EnumEngineType;
import dragonshoard.api.enums.EnumLaserTableType;
import dragonshoard.api.enums.EnumMachineState;
import dragonshoard.api.enums.EnumOptionalSnapshotType;
import dragonshoard.api.enums.EnumPowerStage;
import dragonshoard.api.enums.EnumSpring;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

public final class BuildCraftProperties {

    public static final DirectionProperty BLOCK_FACING =
            DirectionProperty.create("facing", Direction.Plane.HORIZONTAL);

    public static final DirectionProperty BLOCK_FACING_6 =
            DirectionProperty.create("facing");

    public static final EnumProperty<DyeColor> BLOCK_COLOR =
            EnumProperty.create("color", DyeColor.class);

    public static final EnumProperty<EnumSpring> SPRING_TYPE =
            EnumProperty.create("type", EnumSpring.class);

    public static final EnumProperty<EnumEngineType> ENGINE_TYPE =
            EnumProperty.create("type", EnumEngineType.class);

    public static final EnumProperty<EnumLaserTableType> LASER_TABLE_TYPE =
            EnumProperty.create("type", EnumLaserTableType.class);

    public static final EnumProperty<EnumMachineState> MACHINE_STATE =
            EnumProperty.create("state", EnumMachineState.class);

    public static final EnumProperty<EnumPowerStage> ENERGY_STAGE =
            EnumProperty.create("stage", EnumPowerStage.class);

    public static final EnumProperty<EnumOptionalSnapshotType> SNAPSHOT_TYPE =
            EnumProperty.create("snapshot_type", EnumOptionalSnapshotType.class);

    public static final EnumProperty<EnumDecoratedBlock> DECORATED_BLOCK =
            EnumProperty.create("decoration_type", EnumDecoratedBlock.class);

    public static final IntegerProperty GENERIC_PIPE_DATA =
            IntegerProperty.create("pipe_data", 0, 15);

    public static final IntegerProperty LED_POWER =
            IntegerProperty.create("led_power", 0, 3);

    public static final BooleanProperty JOINED_BELOW =
            BooleanProperty.create("joined_below");

    public static final BooleanProperty MOVING =
            BooleanProperty.create("moving");

    public static final BooleanProperty LED_DONE =
            BooleanProperty.create("led_done");

    public static final BooleanProperty ACTIVE =
            BooleanProperty.create("active");

    public static final BooleanProperty VALID =
            BooleanProperty.create("valid");

    public static final BooleanProperty CONNECTED_UP =
            BooleanProperty.create("connected_up");

    public static final BooleanProperty CONNECTED_DOWN =
            BooleanProperty.create("connected_down");

    public static final BooleanProperty CONNECTED_EAST =
            BooleanProperty.create("connected_east");

    public static final BooleanProperty CONNECTED_WEST =
            BooleanProperty.create("connected_west");

    public static final BooleanProperty CONNECTED_NORTH =
            BooleanProperty.create("connected_north");

    public static final BooleanProperty CONNECTED_SOUTH =
            BooleanProperty.create("connected_south");

    public static final Map<Direction, Property<Boolean>> CONNECTED_MAP;

    public static final int UPDATE_NONE = 0;
    public static final int UPDATE_NEIGHBOURS = 1;
    public static final int MARK_BLOCK_FOR_UPDATE = 2;
    public static final int UPDATE_EVEN_CLIENT = 6;
    public static final int MARK_THIS_AND_NEIGHBOURS = 3;
    public static final int UPDATE_ALL = 9;

    static {
        Map<Direction, Property<Boolean>> map = Maps.newEnumMap(Direction.class);

        map.put(Direction.DOWN, CONNECTED_DOWN);
        map.put(Direction.UP, CONNECTED_UP);
        map.put(Direction.EAST, CONNECTED_EAST);
        map.put(Direction.WEST, CONNECTED_WEST);
        map.put(Direction.NORTH, CONNECTED_NORTH);
        map.put(Direction.SOUTH, CONNECTED_SOUTH);

        CONNECTED_MAP = Maps.immutableEnumMap(map);
    }

    private BuildCraftProperties() {
    }
}
