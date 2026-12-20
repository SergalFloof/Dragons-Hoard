
package dragonshoard.arboretum.core.render;

public enum ResourceType {
    ITEM("item"),
    Block("block"),
    GUI("gui"),
    FX("fx"),
    ENTITY("entity");

    private final String name;

    ResourceType(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}
