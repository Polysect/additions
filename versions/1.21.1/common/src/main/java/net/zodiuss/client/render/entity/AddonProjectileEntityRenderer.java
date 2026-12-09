package net.zodiuss.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.zodiuss.entity.AddonProjectileEntity;

public final class AddonProjectileEntityRenderer extends EntityRenderer<AddonProjectileEntity> {
    private final ItemRenderer itemRenderer;

    public AddonProjectileEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        itemRenderer = context.getItemRenderer();
    }

    @Override
    protected int getBlockLightLevel(AddonProjectileEntity entity, BlockPos position) {
        return 15;
    }

    @Override
    public ResourceLocation getTextureLocation(AddonProjectileEntity entity) {
        return entity.getTexture().withPath(path -> "textures/" + path + ".png");
    }

    @Override
    public void render(AddonProjectileEntity entity, float yaw, float partialTicks, PoseStack poses, MultiBufferSource buffers, int light) {
        var state = AddonProjectileEntityRenderState.extract(entity, partialTicks);
        poses.pushPose();
        if (!state.item().isEmpty()) {
            poses.translate(0.0F, 0.0625F, 0.0F);
            poses.scale(0.5F, 0.5F, 0.5F);
            poses.mulPose(Axis.YP.rotation(state.ageInTicks() * 0.15F));
            itemRenderer.renderStatic(state.item(), ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, poses, buffers, entity.level(), entity.getId());
        } else {
            poses.scale(0.5F, 0.5F, 0.5F);
            poses.mulPose(entityRenderDispatcher.cameraOrientation());
            VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutout(getTextureLocation(entity)));
            vertex(poses.last(), consumer, light, -0.5F, -0.25F, 0, 1);
            vertex(poses.last(), consumer, light, 0.5F, -0.25F, 1, 1);
            vertex(poses.last(), consumer, light, 0.5F, 0.75F, 1, 0);
            vertex(poses.last(), consumer, light, -0.5F, 0.75F, 0, 0);
        }
        poses.popPose();
        super.render(entity, yaw, partialTicks, poses, buffers, light);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer consumer, int light, float x, float y, float u, float v) {
        consumer.addVertex(pose, x, y, 0).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose, 0, 1, 0);
    }
}
