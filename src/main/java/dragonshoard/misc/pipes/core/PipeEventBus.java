
package dragonshoard.misc.pipes.core;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dragonshoard.api.pipes.core.PipeEvent;
import dragonshoard.api.pipes.core.PipeEventHandler;
import dragonshoard.api.pipes.core.PipeEventPriority;

public class PipeEventBus {
    public static final boolean DEBUG = false;

    private static final Map<Class<?>, List<Handler>> allHandlers =
            new HashMap<>();

    private final List<LocalHandler> currentHandlers =
            new ArrayList<>();

    private static List<LocalHandler> getAndBindHandlers(Object obj) {
        Class<?> cls = obj instanceof Class<?>
                ? (Class<?>) obj
                : obj.getClass();

        List<Handler> handlerList = getHandlers(cls);
        List<LocalHandler> list = new ArrayList<>();

        for (Handler handler : handlerList) {
            LocalHandler bound = handler.bindTo(obj);

            if (bound != null) {
                list.add(bound);
            }
        }

        return list;
    }

    private static List<Handler> getHandlers(Class<?> cls) {
        if (!allHandlers.containsKey(cls)) {
            List<Handler> list = new ArrayList<>();

            Class<?> superCls = cls.getSuperclass();

            if (superCls != null) {
                list.addAll(getHandlers(superCls));
            }

            for (Method method : cls.getDeclaredMethods()) {
                PipeEventHandler annot =
                        method.getAnnotation(PipeEventHandler.class);

                if (annot == null) {
                    continue;
                }

                Parameter[] params = method.getParameters();

                if (params.length != 1) {
                    throw new IllegalStateException(
                            "Cannot annotate " + method
                            + " with @PipeEventHandler as it had an "
                            + "incorrect number of parameters ("
                            + Arrays.toString(params) + ")"
                    );
                }

                Parameter parameter = params[0];

                if (!PipeEvent.class.isAssignableFrom(
                        parameter.getType())) {
                    throw new IllegalStateException(
                            "Cannot annotate " + method
                            + " with @PipeEventHandler as it did not "
                            + "take a pipe event! ("
                            + parameter.getType() + ")"
                    );
                }

                MethodHandle handle;

                try {
                    handle = MethodHandles.publicLookup()
                            .unreflect(method);
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException(
                            "Cannot annotate " + method
                            + " with @PipeEventHandler as there was "
                            + "a problem with it!",
                            e
                    );
                }

                boolean isStatic =
                        Modifier.isStatic(method.getModifiers());

                String methodName = method.toString();

                list.add(new Handler(
                        annot.priority(),
                        annot.receiveCancelled(),
                        isStatic,
                        methodName,
                        handle,
                        parameter.getType()
                ));
            }

            allHandlers.put(cls, list);
            return list;
        }

        return allHandlers.get(cls);
    }

    public void registerHandler(Object obj) {
        if (obj == null) {
            return;
        }

        currentHandlers.addAll(getAndBindHandlers(obj));
        Collections.sort(currentHandlers);
    }

    public void unregisterHandler(Object obj) {
        if (obj == null) {
            return;
        }

        currentHandlers.removeIf(next -> next.target == obj);
    }

    /**
     * Sends this event to all registered handlers.
     *
     * @return True if at least one event handler was called.
     */
    public boolean fireEvent(PipeEvent event) {
        boolean handled = false;

        if (DEBUG) {
            String error = event.checkStateForErrors();

            if (error != null) {
                throw new IllegalArgumentException(
                        "The event " + event.getClass()
                        + " was in an invalid state when firing!\n"
                        + "(error = " + error + ")"
                );
            }
        }

        for (LocalHandler handler : currentHandlers) {
            handled |= handler.handleEvent(event);

            if (DEBUG) {
                String error = event.checkStateForErrors();

                if (error != null) {
                    throw new IllegalStateException(
                            "The event " + event.getClass()
                            + " was in an invalid state after being "
                            + "handled by " + handler.methodName
                            + " (error = " + error + ")"
                    );
                }
            }
        }

        return handled;
    }

    public static class Handler {
        final PipeEventPriority priority;
        final boolean receiveCanceled;
        final boolean isStatic;
        final String methodName;
        final MethodHandle handle;
        final Class<?> eventClassHandled;

        public Handler(
                PipeEventPriority priority,
                boolean receiveCanceled,
                boolean isStatic,
                String methodName,
                MethodHandle handle,
                Class<?> eventClassHandled) {

            this.priority = priority;
            this.receiveCanceled = receiveCanceled;
            this.isStatic = isStatic;
            this.methodName = methodName;
            this.handle = handle;
            this.eventClassHandled = eventClassHandled;
        }

        public LocalHandler bindTo(Object obj) {
            if (!isStatic && obj instanceof Class<?>) {
                return null;
            }

            MethodHandle bound = isStatic
                    ? handle
                    : handle.bindTo(obj);

            return new LocalHandler(
                    priority,
                    receiveCanceled,
                    obj,
                    methodName,
                    eventClassHandled,
                    bound
            );
        }
    }

    public static class LocalHandler
            implements Comparable<LocalHandler> {

        final PipeEventPriority priority;
        final boolean receiveCanceled;
        final Object target;
        final String methodName;
        final Class<?> classHandled;
        final MethodHandle handle;

        public LocalHandler(
                PipeEventPriority priority,
                boolean receiveCanceled,
                Object target,
                String methodName,
                Class<?> classHandled,
                MethodHandle handle) {

            this.priority = priority;
            this.receiveCanceled = receiveCanceled;
            this.target = target;
            this.methodName = methodName;
            this.classHandled = classHandled;
            this.handle = handle;
        }

        public boolean handleEvent(PipeEvent event) {
            if (!receiveCanceled && event.isCanceled()) {
                return false;
            }

            if (classHandled.isAssignableFrom(event.getClass())) {
                try {
                    handle.invoke(event);
                    return true;
                } catch (Throwable e) {
                    throw new IllegalStateException(e);
                }
            }

            return false;
        }

        @Override
        public int compareTo(LocalHandler other) {
            return priority.compareTo(other.priority);
        }
    }
}
