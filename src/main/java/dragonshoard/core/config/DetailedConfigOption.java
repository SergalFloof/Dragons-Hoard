package dragonshoard.core.config;

import dragonshoard.api.core.BCLog;
import dragonshoard.core.expression.DefaultContexts;
import dragonshoard.core.expression.InternalCompiler;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.InvalidExpressionException;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

public class DetailedConfigOption {

    private static final Set<DetailedConfigOption> allRegistered = new HashSet<>();

    private final String id;
    private final String defaultVal;

    String cache;
    boolean hasWarned;

    private boolean cacheBoolean;
    private long cacheLong;
    private double cacheDouble;
    private IExpressionNode cacheExpression;

    public DetailedConfigOption(String name, String defaultVal) {
        this.id = name;
        this.defaultVal = defaultVal;
        allRegistered.add(this);
    }

    public static void reloadAll() {
        for (DetailedConfigOption dco : allRegistered) {
            dco.reload();
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != getClass()) return false;
        return ((DetailedConfigOption) obj).id.equals(this.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    protected void reload() {
        this.cache = null;
        this.cacheExpression = null;
    }

    public final String defaultValue() {
        return this.defaultVal;
    }

    protected boolean refresh() {
        FileConfigManager manager = BCCoreConfig.detailedConfigManager;

        /*
         * Client models can be requested while Minecraft is rendering the
         * first screen, before the mod has finished registering its configs.
         * Use the declared default until the detailed config manager exists.
         * Once it is available, normal refreshes will pick up the configured
         * value.
         */
        if (manager == null) {
            if (this.cache == null) {
                this.cache = this.defaultVal;
                return true;
            }

            return false;
        }

        return manager.refresh(this, this.id);
    }

    public String getAsString() {
        refresh();
        return this.cache;
    }

    public boolean getAsBoolean() {
        if (refresh()) {
            this.cacheBoolean = "true".equals(this.cache);
        }
        return this.cacheBoolean;
    }

    public long getAsLong() {
        if (refresh()) {
            try {
                this.cacheLong = Long.parseLong(this.cache);
            } catch (NumberFormatException nfe) {
                BCLog.logger.warn(
                    "Invalid option for " + this.id + ":" + this.cache
                        + ", wanted an integer! " + nfe.getMessage()
                );
                this.cacheLong = 0L;
            }
        }
        return this.cacheLong;
    }

    public double getAsDouble() {
        if (refresh()) {
            try {
                this.cacheDouble = Double.parseDouble(this.cache);
            } catch (NumberFormatException nfe) {
                BCLog.logger.warn(
                    "Invalid option for " + this.id + ":" + this.cache
                        + ", wanted a floating-point! " + nfe.getMessage()
                );
                this.cacheDouble = 0.0D;
            }
        }
        return this.cacheDouble;
    }

    public IExpressionNode getAsExpression() {
        if (refresh()) {
            try {
                String string = getAsString();
                this.cacheExpression = InternalCompiler.compileExpression(
                    string,
                    DefaultContexts.createWithAll()
                );
            } catch (InvalidExpressionException iee) {
                BCLog.logger.warn(
                    "Invalid expression for " + this.id + ":" + this.cache
                        + ", wanted a valid expression!"
                );
                BCLog.logger.warn("Error: " + iee.getMessage());
                this.cacheLong = 0L;
            }
        }
        return this.cacheExpression;
    }

    public int getAsInt() {
        return (int) getAsLong();
    }

    public char getAsChar() {
        return (char) (int) getAsLong();
    }

    public byte getAsByte() {
        return (byte) (int) getAsLong();
    }

    public float getAsFloat() {
        return (float) getAsDouble();
    }

    public float getAsFloatCapped(float min, float max) {
        return Math.min(max, Math.max(min, getAsFloat()));
    }

    public enum ReloadListener implements ResourceManagerReloadListener {
        INSTANCE;

        @Override
        public void onResourceManagerReload(ResourceManager resourceManager) {
            DetailedConfigOption.reloadAll();
        }
    }
}