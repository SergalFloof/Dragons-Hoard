package dragonshoard.core.network.cache;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.Queue;
import java.util.function.Supplier;

import dragonshoard.api.core.BCDebugging;
import dragonshoard.api.core.BCLog;
import dragonshoard.core.network.MessageManager;
import dragonshoard.core.network.PacketBufferBC;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.server.ServerLifecycleHooks;

public abstract class NetworkedObjectCache<T> {

    static final boolean DEBUG_LOG =
            BCDebugging.shouldDebugLog("lib.net.cache");

    static final boolean DEBUG_CPLX =
            BCDebugging.shouldDebugComplex("lib.net.cache");

    protected final T defaultObject;

    private final Int2ObjectMap<T> serverIdToObject =
            new Int2ObjectOpenHashMap<>();

    private final Object2IntMap<T> serverObjectToId =
            createObject2IntMap();

    private int serverCurrentId;

    private final Int2ObjectMap<Link> clientObjects =
            new Int2ObjectOpenHashMap<>();

    private final Queue<Link> clientUnknowns =
            new LinkedList<>();

    private final ServerView serverView = new ServerView();
    private final ClientView clientView = new ClientView();

    protected NetworkedObjectCache(T defaultObject) {
        this.defaultObject = defaultObject;
        serverObjectToId.defaultReturnValue(-1);
    }

    public ServerView server() {
        if (DEBUG_LOG) {
            MinecraftServer server =
                    ServerLifecycleHooks.getCurrentServer();

            if (server == null || !server.isSameThread()) {
                throw new IllegalStateException(
                        "Server cache accessed outside the server thread"
                );
            }
        }

        return serverView;
    }

    public ClientView client() {
        if (DEBUG_LOG && !Minecraft.getInstance().isSameThread()) {
            throw new IllegalStateException(
                    "Client cache accessed outside the client thread"
            );
        }

        return clientView;
    }

    public class ServerView {

        private ServerView() {
        }

        public int store(T value) {
            return serverStore(value);
        }

        public int getId(T value) {
            return serverGetId(value);
        }
    }

    public class ClientView {

        private ClientView() {
        }

        public Link retrieve(int id) {
            return clientRetrieve(id);
        }
    }

    public class Link implements Supplier<T> {

        private T actual;
        final int id;

        private Link(int id) {
            this.id = id;
        }

        @Override
        public T get() {
            return actual == null ? defaultObject : actual;
        }

        public boolean hasBeenReceived() {
            return actual != null;
        }
    }

    protected String getCacheName() {
        return getClass().getSimpleName();
    }

    private int serverStore(T object) {
        int current = serverObjectToId.getInt(object);

        if (current == -1) {
            int id = serverCurrentId++;
            T copy = copyOf(object);

            serverObjectToId.put(copy, id);
            serverIdToObject.put(id, copy);

            if (DEBUG_CPLX) {
                BCLog.logger.info(
                        "[lib.net.cache] The cache "
                                + getNameAndId()
                                + " stored #"
                                + id
                                + " as "
                                + describeObject(copy)
                );
            }

            return id;
        }

        return current;
    }

    private int serverGetId(T object) {
        return serverObjectToId.getInt(object);
    }

    private Link clientRetrieve(int id) {
        Link current = clientObjects.get(id);

        if (current == null) {
            if (DEBUG_CPLX) {
                BCLog.logger.info(
                        "[lib.net.cache] The cache "
                                + getNameAndId()
                                + " tried to retrieve #"
                                + id
                                + " for the first time"
                );
            }

            current = new Link(id);
            clientUnknowns.add(current);
            clientObjects.put(id, current);
        }

        return current;
    }

    void writeObjectServer(int id, PacketBufferBC buffer) {
        T object = serverIdToObject.get(id);

        if (object == null) {
            throw new IllegalArgumentException(
                    "Unknown object cache ID: " + id
            );
        }

        writeObject(object, buffer);
    }

    void readObjectClient(int id, PacketBufferBC buffer)
            throws IOException {
        Link link = clientRetrieve(id);
        link.actual = readObject(buffer);

        if (DEBUG_CPLX) {
            BCLog.logger.info(
                    "[lib.net.cache] The cache "
                            + getNameAndId()
                            + " just received #"
                            + id
                            + " as "
                            + describeObject(link.actual)
            );
        }
    }

    private String describeObject(T object) {
        if (object instanceof FluidStack fluid) {
            return fluid.toString();
        }

        return String.valueOf(object);
    }

    final String getNameAndId() {
        return "("
                + BuildCraftObjectCaches.CACHES.indexOf(this)
                + " = "
                + getCacheName()
                + ")";
    }

    void onClientWorldTick() {
        int[] ids = new int[clientUnknowns.size()];

        for (int i = 0; i < ids.length; i++) {
            ids[i] = clientUnknowns.remove().id;
        }

        if (ids.length > 0) {
            if (DEBUG_CPLX) {
                BCLog.logger.info(
                        "[lib.net.cache] The cache "
                                + getNameAndId()
                                + " requests IDs "
                                + Arrays.toString(ids)
                );
            }

            MessageManager.sendToServer(
                    new MessageObjectCacheRequest(this, ids)
            );
        }
    }

    void onClientJoinServer() {
        clientObjects.clear();
        clientUnknowns.clear();
    }

    protected abstract Object2IntMap<T> createObject2IntMap();

    protected abstract void writeObject(
            T object,
            PacketBufferBC buffer
    );

    protected abstract T readObject(
            PacketBufferBC buffer
    ) throws IOException;

    protected abstract T copyOf(T object);
}