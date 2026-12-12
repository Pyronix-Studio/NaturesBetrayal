package es.pyronixstudio.natures_betrayal.forge.client;

import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.common.registries.ClientRegistries;
import es.pyronixstudio.natures_betrayal.forge.client.registries.RegistriesForgeClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NaturesBetrayal.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class NaturesBetrayalForgeClient {

    static {
        ClientRegistries.load();
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        RegistriesForgeClient.registerRenderers(event);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        RegistriesForgeClient.registerLayerDefinitions(event);
    }

    private NaturesBetrayalForgeClient() {}
}
