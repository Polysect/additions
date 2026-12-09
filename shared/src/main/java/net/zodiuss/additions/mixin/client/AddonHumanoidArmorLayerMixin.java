package net.zodiuss.additions.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.zodiuss.client.render.armor.AddonArmorRendering;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class AddonHumanoidArmorLayerMixin extends RenderLayer<HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
    @Shadow @Final private EquipmentLayerRenderer equipmentRenderer;

    protected AddonHumanoidArmorLayerMixin(RenderLayerParent<HumanoidRenderState, HumanoidModel<HumanoidRenderState>> parent) {
        super(parent);
    }

    @Inject(method = "renderArmorPiece", at = @At("HEAD"), cancellable = true)
    private void additions$renderArmor(PoseStack poses, SubmitNodeCollector collector, ItemStack stack,
                                      EquipmentSlot slot, int light, HumanoidRenderState state, CallbackInfo callback) {
        if (AddonArmorRendering.render(poses, collector, stack, slot, light, state, getParentModel(), equipmentRenderer)) {
            callback.cancel();
        }
    }
}
