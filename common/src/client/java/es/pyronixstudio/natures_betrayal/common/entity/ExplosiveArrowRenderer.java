package es.pyronixstudio.natures_betrayal.common.entity;

import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class ExplosiveArrowRenderer extends ArrowRenderer<ExplosiveArrowEntity> {

    private static final ResourceLocation RESOURCE_LOCATION = NaturesBetrayal.resource("textures/entity/projectiles/explosive_arrow.png");

    public ExplosiveArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(ExplosiveArrowEntity entity) {
        return RESOURCE_LOCATION;
    }
}
