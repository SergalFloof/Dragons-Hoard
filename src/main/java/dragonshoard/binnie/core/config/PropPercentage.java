
package dragonshoard.binnie.core.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Field;

@Retention(RetentionPolicy.RUNTIME)
@ConfigProperty.Type(propertyClass = PropPercentage.PropertyPercentage.class)
public @interface PropPercentage {

    int upper() default 100;

    int lower() default 0;

    class PropertyPercentage extends PropertyBase<Integer, PropPercentage> {

        public PropertyPercentage(
                final Field field,
                final BinnieConfiguration file,
                final ConfigProperty configProperty,
                final PropPercentage annotedProperty
        ) throws IllegalArgumentException, IllegalAccessException {
            super(field, file, configProperty, annotedProperty);
        }

        @Override
        protected ForgeConfigSpec.IntValue getProperty() {
            return this.getFile().defineInRange(
                    this.getCategory(),
                    this.getKey(),
                    this.getDefaultValue(),
                    this.getAnnotatedProperty().lower(),
                    this.getAnnotatedProperty().upper(),
                    java.util.List.of(
                            "Default value is " + this.getDefaultValue() + "%.",
                            "Range is "
                                    + this.getAnnotatedProperty().lower()
                                    + '-'
                                    + this.getAnnotatedProperty().upper()
                                    + "%."
                    )
            );
        }

        @Override
        protected Integer getConfigValue() {
            return super.getProperty().get();
        }

        @Override
        protected void addComments() {
            this.addComment("Default value is " + this.getDefaultValue() + "%.");
            this.addComment(
                    "Range is "
                            + this.getAnnotatedProperty().lower()
                            + '-'
                            + this.getAnnotatedProperty().upper()
                            + "%."
            );
        }
    }
}
