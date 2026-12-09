package net.zodiuss.additions.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.zodiuss.client.render.armor.AddonCustomCube;
import net.zodiuss.client.render.armor.AddonArmorPolygon;
import net.zodiuss.client.render.armor.AddonArmorPolygonRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Renders Additions' arbitrary per-face UV cubes directly.
 *
 * <p>Sodium precomputes a standard cuboid when {@link ModelPart.Cube} is
 * constructed. Additions has to supply its per-face polygons after that
 * construction, so Sodium's cached cuboid otherwise contains the empty
 * placeholder geometry. Handling only marked cubes here preserves Sodium's
 * fast path for every normal Minecraft cube.</p>
 */
@Mixin(value = ModelPart.Cube.class, priority = 2000)
public abstract class AddonCustomCubeRenderMixin implements AddonCustomCube {
    @Unique
    private AddonArmorPolygon[] additions$customPolygons;

    @Override
    public void additions$setCustomPolygons(AddonArmorPolygon[] polygons) {
        this.additions$customPolygons = polygons;
    }

    @Override
    public AddonArmorPolygon[] additions$getCustomPolygons() {
        return this.additions$customPolygons;
    }

    @Inject(method = "compile", at = @At("HEAD"), cancellable = true)
    private void additions$renderCustomPolygons(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            int lightCoords,
            int overlayCoords,
            int color,
            CallbackInfo ci
    ) {
        if (this.additions$customPolygons == null) {
            return;
        }

        AddonArmorPolygonRenderer.render(this.additions$customPolygons, pose, consumer, lightCoords, overlayCoords, color);

        ci.cancel();
    }
}
