
package dragonshoard.binnie.core.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Field;

@Retention(RetentionPolicy.RUNTIME)
@ConfigProperty.Type(propertyClass = PropDouble.PropertyDouble.class)
public @interface PropDouble {

    class PropertyDouble extends PropertyBase<Double, PropDouble> {

        public PropertyDouble(
                final Field field,
                final BinnieConfiguration file,
                final ConfigProperty configProperty,
                final PropDouble annotedProperty
        ) throws IllegalArgumentException, IllegalAccessException {
            super(field, file, configProperty, annotedProperty);
        }

        @Override
        protected ForgeConfigSpec.DoubleValue getProperty() {
            return this.getFile().defineDouble(
                    this.getCategory(),
                    this.getKey(),
                    this.getDefaultValue(),
                    java.util.List.of(
                            "Default value is " + this.getDefaultValue() + '.'
                    )
            );
        }

        @Override
        protected Double getConfigValue() {
            return super.getProperty().get();
        }

        @Override
        protected void addComments() {
            this.addComment("Default value is " + this.getDefaultValue() + '.');
        }
    }
}
