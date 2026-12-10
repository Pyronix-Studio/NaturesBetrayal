package es.pyronixstudio.natures_betrayal.common.registries;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public final class DeferredRegistry<T> {

    public static final class RegistryObject<T> {

        private final String name;
        private final Supplier<T> factory;
        private T value;

        private RegistryObject(String name, Supplier<T> factory) {
            this.name = name;
            this.factory = factory;
        }

        public String getName() {
            return name;
        }

        public T create() {
            return factory.get();
        }

        public T get() {
            if (value == null)
                throw new IllegalStateException("Registry object not registered yet: " + name);
            return value;
        }

        public boolean isRegistered() {
            return value != null;
        }

        public void setRegistered(T value) {
            if (this.value != null)
                throw new IllegalStateException("Registry object already registered: " + name);
            if (value == null)
                throw new IllegalArgumentException("Registered value cannot be null: " + name);
            this.value = value;
        }
    }

    private final Map<String, RegistryObject<T>> objects = new LinkedHashMap<>();

    public RegistryObject<T> register(String name, Supplier<T> factory) {
        if (objects.containsKey(name))
            throw new IllegalStateException("Duplicate registry object: " + name);
        RegistryObject<T> object = new RegistryObject<>(name, factory);
        objects.put(name, object);
        return object;
    }

    public RegistryObject<T> get(String name) {
        RegistryObject<T> object = objects.get(name);
        if (object == null)
            throw new IllegalArgumentException("Unknown registry object: " + name);
        return object;
    }

    public Collection<RegistryObject<T>> getObjects() {
        return objects.values();
    }

    public void forEach(BiConsumer<String, RegistryObject<T>> consumer) {
        objects.forEach(consumer);
    }
}
