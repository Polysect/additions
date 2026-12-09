package net.zodiuss.client.render.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.Equippable;
import net.zodiuss.Additions;

public final class AddonArmorRendering {
    private AddonArmorRendering() {
    }

    public static boolean render(PoseStack poses, SubmitNodeCollector collector, ItemStack stack,
                                 EquipmentSlot slot, int light, HumanoidRenderState state,
                                 HumanoidModel<HumanoidRenderState> parent, EquipmentLayerRenderer equipmentRenderer) {
        var itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!Additions.MOD_ID.equals(itemId.getNamespace())) {
            return false;
        }
        var model = AddonArmorModelRegistry.getModel(itemId.getPath());
        var definition = AddonArmorModelRegistry.getDefinition(itemId.getPath());
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (model == null || definition == null || equippable == null || equippable.slot() != slot) {
            return false;
        }
        Model<HumanoidRenderState> animated = new Model<>(model.root(), RenderTypes::armorCutoutNoCull) {
            @Override
            public void setupAnim(HumanoidRenderState renderState) {
                resetPose();
                parent.setupAnim(renderState);
                AddonArmorRendering.copyTransforms(parent.root(), model.root());
                model.head.visible = slot == EquipmentSlot.HEAD;
                model.hat.visible = slot == EquipmentSlot.HEAD;
                model.body.visible = slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS;
                model.leftArm.visible = model.rightArm.visible = slot == EquipmentSlot.CHEST;
                model.leftLeg.visible = model.rightLeg.visible = slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
            }
        };
        var layer = slot == EquipmentSlot.LEGS ? EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS : EquipmentClientInfo.LayerType.HUMANOID;
        if (definition.texture().isPresent()) {
            var texture = new AddonArmorEquipmentLayers.Layer(definition.texture().get(), false, 0).textureLocation(layer.getSerializedName());
            int color = DyedItemColor.getOrDefault(stack, -1);
            collector.submitModel(animated, state, poses, RenderTypes.armorCutoutNoCull(texture), light, OverlayTexture.NO_OVERLAY, color, null, state.outlineColor);
            if (stack.hasFoil()) {
                collector.submitModel(animated, state, poses, RenderTypes.trimmedArmorGlint(), light, OverlayTexture.NO_OVERLAY, color, null, state.outlineColor);
            }
        } else if (equippable.assetId().isPresent()) {
            equipmentRenderer.renderLayers(layer, equippable.assetId().get(), animated, state, stack, poses, collector, light, state.outlineColor);
        }
        return true;
    }

    private static void copyTransforms(ModelPart source, ModelPart target) {
        target.loadPose(source.storePose());
        target.xScale = source.xScale;
        target.yScale = source.yScale;
        target.zScale = source.zScale;
        for (AddonArmorPart part : AddonArmorPart.values()) {
            if (source.hasChild(part.id()) && target.hasChild(part.id())) {
                copyTransforms(source.getChild(part.id()), target.getChild(part.id()));
            }
        }
    }
}
