package es.pyronixstudio.natures_betrayal.forge.client.registries;

import es.pyronixstudio.natures_betrayal.common.registries.ClientRegistries;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class RegistriesForgeClient {



    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ClientRegistries.ENTITY_RENDERER.forEachEntity(event::registerEntityRenderer);
    }
    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ClientRegistries.LAYER_DEFINITION.forEach(event::registerLayerDefinition);
    }

    private RegistriesForgeClient() {}
}
