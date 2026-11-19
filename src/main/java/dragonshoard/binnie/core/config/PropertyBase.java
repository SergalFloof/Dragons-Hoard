
package dragonshoard.binnie.core.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

abstract class PropertyBase<ValueType, AnnotationType extends Annotation> {

    private final BinnieConfiguration file;
    private final ForgeConfigSpec.ConfigValue<ValueType> property;
    private final ValueType defaultValue;
    private final AnnotationType annotatedProperty;
    private final ConfigProperty configProperty;
    private final List<String> comments;
    private final Field field;

    protected PropertyBase(
            final Field field,
            final BinnieConfiguration file,
            final ConfigProperty configProperty,
            final AnnotationType annotatedProperty
    ) throws IllegalArgumentException, IllegalAccessException {

        this.comments = new ArrayList<>();
        this.field = field;
        this.file = file;
        this.configProperty = configProperty;
        this.annotatedProperty = annotatedProperty;
        this.defaultValue = this.getDefaultValue(field);

        for (final String comment : configProperty.comment()) {
            this.addComment(comment);
        }

        this.addComments();

        this.property = this.getProperty();

        field.set(null, this.getConfigValue());
    }

    protected ForgeConfigSpec.ConfigValue<ValueType> getProperty() {
        return this.file.define(
                this.getCategory(),
                this.getKey(),
                this.defaultValue,
                this.comments
        );
    }

    protected abstract ValueType getConfigValue();

    protected abstract void addComments();

    protected String getCategory() {
        return this.configProperty.category().isEmpty()
                ? this.annotatedProperty.annotationType()
                        .getAnnotation(ConfigProperty.Type.class).category()
                : this.configProperty.category();
    }

    protected String getKey() {
        return this.configProperty.key();
    }

    @SuppressWarnings("unchecked")
    protected ValueType getDefaultValue(final Field field)
            throws IllegalArgumentException, IllegalAccessException {
        return (ValueType) field.get(null);
    }

    protected void addComment(final String comment) {
        this.comments.add(comment);
    }

    protected String getComment() {
        return String.join(" ", this.comments);
    }

    public BinnieConfiguration getFile() {
        return this.file;
    }

    public ValueType getDefaultValue() {
        return this.defaultValue;
    }

    public AnnotationType getAnnotatedProperty() {
        return this.annotatedProperty;
    }
}
