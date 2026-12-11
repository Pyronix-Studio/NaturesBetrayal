package es.pyronixstudio.natures_betrayal.common.registries;

public final class ClientRegistries {

    public static EntityRendererRegistry ENTITY_RENDERER;
    public static LayerDefinitionRegistry LAYER_DEFINITION;

    private static boolean loaded;

    private ClientRegistries() {
    }

    public static void load() {
        if (loaded) return;
        LAYER_DEFINITION = new LayerDefinitionRegistry();
        ENTITY_RENDERER = new EntityRendererRegistry();
        loaded = true;
    }
}
