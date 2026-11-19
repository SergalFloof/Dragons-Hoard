package dragonshoard.binnie.core.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Field;

@Retention(RetentionPolicy.RUNTIME)
@ConfigProperty.Type(propertyClass = PropBoolean.PropertyBoolean.class)
public @interface PropBoolean {

    class PropertyBoolean extends PropertyBase<Boolean, PropBoolean> {

        public PropertyBoolean(
                final Field field,
                final BinnieConfiguration file,
                final ConfigProperty configProperty,
                final PropBoolean annotedProperty
        ) throws IllegalArgumentException, IllegalAccessException {
            super(field, file, configProperty, annotedProperty);
        }

        @Override
        protected ForgeConfigSpec.BooleanValue getProperty() {
            return (ForgeConfigSpec.BooleanValue) this.getFile().define(
                    this.getCategory(),
                    this.getKey(),
                    this.getDefaultValue(),
                    java.util.List.of(
                            "Default value is " + this.getDefaultValue() + '.'
                    )
            );
        }

        @Override
        protected Boolean getConfigValue() {
            return super.getProperty().get();
        }

        @Override
        protected void addComments() {
            this.addComment("Default value is " + this.getDefaultValue() + '.');
        }
    }
}