package es.pyronixstudio.natures_betrayal.fabric.client.registries;

import es.pyronixstudio.natures_betrayal.common.registries.ClientRegistries;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public final class RegistriesFabricClient {

    public static void register() {
        ClientRegistries.ENTITY_RENDERER.forEachEntity(EntityRendererRegistry::register);
        ClientRegistries.LAYER_DEFINITION.forEach((location, definition)
                -> EntityModelLayerRegistry.registerModelLayer(location, definition::get));
    }

    private RegistriesFabricClient() {
    }
}
