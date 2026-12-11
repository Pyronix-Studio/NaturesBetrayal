package es.pyronixstudio.natures_betrayal.common.entity.custom_phantom;

import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;

public class CustomPhantomEyesLayer extends EyesLayer<CustomPhantom, CustomPhantomModel<CustomPhantom>> {

    private static final RenderType PHANTOM_EYES = RenderType.eyes(
           NaturesBetrayal.resource("textures/entity/custom_phantom/phantom_eyes.png")
    );

    public CustomPhantomEyesLayer(RenderLayerParent<CustomPhantom, CustomPhantomModel<CustomPhantom>> renderLayerParent) {
        super(renderLayerParent);
    }

    @Override
    public RenderType renderType() {
        return PHANTOM_EYES;
    }
}