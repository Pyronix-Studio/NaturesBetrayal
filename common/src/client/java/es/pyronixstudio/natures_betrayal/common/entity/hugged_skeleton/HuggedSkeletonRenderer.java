package es.pyronixstudio.natures_betrayal.common.entity.hugged_skeleton;

import com.mojang.blaze3d.vertex.PoseStack;
import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.common.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class HuggedSkeletonRenderer extends MobRenderer<HuggedSkeleton, HuggedSkeletonModel<HuggedSkeleton>> {
    private static final ResourceLocation LOCATION = NaturesBetrayal.resource("textures/entity/hugged_skeleton/hugged_skeleton.png");

    public HuggedSkeletonRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new HuggedSkeletonModel<>(ctx.bakeLayer(ClientRegistries.LAYER_DEFINITION.HUGGED_SKELETON)), 0.75F);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(HuggedSkeleton entity) {
        return LOCATION;
    }

    @Override
    protected void setupRotations(HuggedSkeleton entity, PoseStack stack, float ageInTicks, float rotationYaw, float partialTicks, float scale) {
        super.setupRotations(entity, stack, ageInTicks, rotationYaw, partialTicks, scale);
    }
}
