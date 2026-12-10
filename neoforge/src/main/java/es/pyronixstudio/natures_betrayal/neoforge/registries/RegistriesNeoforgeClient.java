package es.pyronixstudio.natures_betrayal.neoforge.registries;

import es.pyronixstudio.natures_betrayal.common.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RegistriesNeoforgeClient {

    public static void register(IEventBus eventBus) {
        eventBus.addListener(RegistriesNeoforgeClient::registerRenderers);
        eventBus.addListener(RegistriesNeoforgeClient::registerLayerDefinitions);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        Registries.ENTITY_RENDERER.forEachEntity(event::registerEntityRenderer);
    }

    private static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        Registries.LAYER_DEFINITION.forEach(event::registerLayerDefinition);
    }

    private RegistriesNeoforgeClient() {
    }
}
