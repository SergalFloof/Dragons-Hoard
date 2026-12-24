package dragonshoard.api.statements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class StatementManager {

    public static Map<String, IStatement> statements = new HashMap<>();
    public static Map<String, IParameterReader> parameters = new HashMap<>();
    public static Map<String, IParamReaderBuf> paramsBuf = new HashMap<>();

    private static final List<ITriggerProvider> triggerProviders = new LinkedList<>();
    private static final List<IActionProvider> actionProviders = new LinkedList<>();

    static {
        registerParameter(StatementParameterItemStack::new);
    }

    private StatementManager() {
    }

    public static void registerTriggerProvider(ITriggerProvider provider) {
        if (provider != null && !triggerProviders.contains(provider)) {
            triggerProviders.add(provider);
        }
    }

    public static void registerActionProvider(IActionProvider provider) {
        if (provider != null && !actionProviders.contains(provider)) {
            actionProviders.add(provider);
        }
    }

    public static void registerStatement(IStatement statement) {
        statements.put(statement.getUniqueTag(), statement);
    }

    public static void registerParameter(IParameterReader reader) {
        registerParameter(reader, buffer -> reader.readFromNbt(buffer.readNbt()));
    }

    public static void registerParameter(IParameterReader reader, IParamReaderBuf bufferReader) {
        String name = reader.readFromNbt(new CompoundTag()).getUniqueTag();

        registerParameter(name, reader);
        registerParameter(name, bufferReader);
    }

    public static void registerParameter(String name, IParameterReader reader) {
        parameters.put(name, reader);
    }

    public static void registerParameter(String name, IParamReaderBuf reader) {
        paramsBuf.put(name, reader);
    }

    public static List<ITriggerExternal> getExternalTriggers(
            Direction side,
            BlockEntity entity
    ) {
        if (entity instanceof IOverrideDefaultStatements override) {
            List<ITriggerExternal> result = override.overrideTriggers();

            if (result != null) {
                return result;
            }
        }

        LinkedHashSet<ITriggerExternal> triggers = new LinkedHashSet<>();

        for (ITriggerProvider provider : triggerProviders) {
            provider.addExternalTriggers(triggers, side, entity);
        }

        return new ArrayList<>(triggers);
    }

    public static List<IActionExternal> getExternalActions(
            Direction side,
            BlockEntity entity
    ) {
        if (entity instanceof IOverrideDefaultStatements override) {
            List<IActionExternal> result = override.overrideActions();

            if (result != null) {
                return result;
            }
        }

        LinkedHashSet<IActionExternal> actions = new LinkedHashSet<>();

        for (IActionProvider provider : actionProviders) {
            provider.addExternalActions(actions, side, entity);
        }

        return new ArrayList<>(actions);
    }

    public static List<ITriggerInternal> getInternalTriggers(IStatementContainer container) {
        LinkedHashSet<ITriggerInternal> triggers = new LinkedHashSet<>();

        for (ITriggerProvider provider : triggerProviders) {
            provider.addInternalTriggers(triggers, container);
        }

        return new ArrayList<>(triggers);
    }

    public static List<IActionInternal> getInternalActions(IStatementContainer container) {
        LinkedHashSet<IActionInternal> actions = new LinkedHashSet<>();

        for (IActionProvider provider : actionProviders) {
            provider.addInternalActions(actions, container);
        }

        return new ArrayList<>(actions);
    }

    public static List<ITriggerInternalSided> getInternalSidedTriggers(
            IStatementContainer container,
            Direction side
    ) {
        LinkedHashSet<ITriggerInternalSided> triggers = new LinkedHashSet<>();

        for (ITriggerProvider provider : triggerProviders) {
            provider.addInternalSidedTriggers(triggers, container, side);
        }

        return new ArrayList<>(triggers);
    }

    public static List<IActionInternalSided> getInternalSidedActions(
            IStatementContainer container,
            Direction side
    ) {
        LinkedHashSet<IActionInternalSided> actions = new LinkedHashSet<>();

        for (IActionProvider provider : actionProviders) {
            provider.addInternalSidedActions(actions, container, side);
        }

        return new ArrayList<>(actions);
    }

    public static IParameterReader getParameterReader(String kind) {
        return parameters.get(kind);
    }

    @FunctionalInterface
    public interface IParamReaderBuf {
        IStatementParameter readFromBuf(FriendlyByteBuf buffer) throws IOException;
    }

    @FunctionalInterface
    public interface IParameterReader {
        IStatementParameter readFromNbt(CompoundTag tag);
    }
}