package es.pyronixstudio.natures_betrayal.fabric.client;

import es.pyronixstudio.natures_betrayal.common.registries.ClientRegistries;
import es.pyronixstudio.natures_betrayal.fabric.client.registries.RegistriesFabricClient;
import net.fabricmc.api.ClientModInitializer;

public class NaturesBetrayalFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientRegistries.load();
        RegistriesFabricClient.register();
    }
}
