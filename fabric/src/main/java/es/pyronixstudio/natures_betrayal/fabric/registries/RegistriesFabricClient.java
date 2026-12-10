package es.pyronixstudio.natures_betrayal.fabric.registries;

import es.pyronixstudio.natures_betrayal.common.registries.Registries;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public final class RegistriesFabricClient {

    public static void register() {
        Registries.ENTITY_RENDERER.forEachEntity(EntityRendererRegistry::register);
        Registries.LAYER_DEFINITION.forEach((location, definition)
                -> EntityModelLayerRegistry.registerModelLayer(location, definition::get));
    }

    private RegistriesFabricClient() {
    }
}
