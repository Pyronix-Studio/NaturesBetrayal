package es.pyronixstudio.natures_betrayal.neoforge.client;

import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.common.registries.ClientRegistries;
import es.pyronixstudio.natures_betrayal.neoforge.client.registries.RegistriesNeoforgeClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(value = NaturesBetrayal.MOD_ID, dist = Dist.CLIENT)
public class NaturesBetrayalNeoforgeClient {

    public NaturesBetrayalNeoforgeClient(IEventBus modEventBus, ModContainer modContainer) {
        ClientRegistries.load();
        RegistriesNeoforgeClient.register(modEventBus);
    }
}
