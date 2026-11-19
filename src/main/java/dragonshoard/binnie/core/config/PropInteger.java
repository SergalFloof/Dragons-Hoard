
package dragonshoard.binnie.core.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Field;

@Retention(RetentionPolicy.RUNTIME)
@ConfigProperty.Type(propertyClass = PropInteger.PropertyInteger.class)
public @interface PropInteger {

    class PropertyInteger extends PropertyBase<Integer, PropInteger> {

        public PropertyInteger(
                final Field field,
                final BinnieConfiguration file,
                final ConfigProperty configProperty,
                final PropInteger annotedProperty
        ) throws IllegalArgumentException, IllegalAccessException {
            super(field, file, configProperty, annotedProperty);
        }

        @Override
        protected ForgeConfigSpec.IntValue getProperty() {
        	return this.getFile().defineInt(
                    this.getCategory(),
                    this.getKey(),
                    this.getDefaultValue(),
                    java.util.List.of(
                            "Default value is " + this.getDefaultValue() + '.'
                    )
            );
        }

        @Override
        protected Integer getConfigValue() {
            return super.getProperty().get();
        }

        @Override
        protected void addComments() {
            this.addComment("Default value is " + this.getDefaultValue() + '.');
        }
    }
}
