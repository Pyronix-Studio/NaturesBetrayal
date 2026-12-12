package es.pyronixstudio.natures_betrayal.common.registries;

public final class Registries {

    public static EntityTypeRegistry ENTITY_TYPES;
    public static ItemRegistry ITEMS;
    public static EntityAttributeRegistry ENTITY_ATTRIBUTES;
    public static KeysRegistry KEYS;

    private static boolean loaded;

    private Registries() {
    }

    public static void load() {
        if (loaded) return;
        ENTITY_TYPES = new EntityTypeRegistry();
        ITEMS = new ItemRegistry();
        ENTITY_ATTRIBUTES = new EntityAttributeRegistry();
        KEYS = new KeysRegistry();
        loaded = true;
    }
}
