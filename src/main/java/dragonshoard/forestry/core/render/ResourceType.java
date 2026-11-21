
package dragonshoard.forestry.core.render;

public enum ResourceType {
    ITEM("items"),
    Block("blocks"),
    GUI("gui"),
    FX("fx"),
    ENTITY("entities");

    private final String name;

    ResourceType(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}
