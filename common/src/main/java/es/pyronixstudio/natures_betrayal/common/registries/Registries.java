package es.pyronixstudio.natures_betrayal.common.registries;

public final class Registries {

    public static EntityTypeRegistry ENTITY_TYPES;
    public static EntityAttributeRegistry ENTITY_ATTRIBUTES;
    public static EntityRendererRegistry ENTITY_RENDERER;
    public static KeysRegistry KEYS;
    public static LayerDefinitionRegistry LAYER_DEFINITION;

    private static boolean loaded;

    private Registries() {
    }

    public static void load() {
        if (loaded) return;
        ENTITY_TYPES = new EntityTypeRegistry();
        ENTITY_ATTRIBUTES = new EntityAttributeRegistry();
        KEYS = new KeysRegistry();
        loaded = true;
    }

    public static void loadClientRegistries() {
        if (ENTITY_RENDERER != null) return;
        LAYER_DEFINITION = new LayerDefinitionRegistry();
        ENTITY_RENDERER = new EntityRendererRegistry();
    }
}
