package net.zodiuss.client.render.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.component.DyedItemColor;
import net.zodiuss.Additions;
import net.zodiuss.addon.AddonRegistry;
import net.zodiuss.addon.item.ItemType;

import java.util.List;

public final class AddonArmorRendering {
    private AddonArmorRendering() {
    }

    public static boolean render(PoseStack poses, MultiBufferSource buffers, LivingEntity entity,
                                 EquipmentSlot slot, int light, HumanoidModel<LivingEntity> parent,
                                 HumanoidModel<LivingEntity> vanillaModel) {
        var stack = entity.getItemBySlot(slot);
        var itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!Additions.MOD_ID.equals(itemId.getNamespace()) || !(stack.getItem() instanceof ArmorItem armorItem)
                || armorItem.getEquipmentSlot() != slot) {
            return false;
        }
        var item = AddonRegistry.getItemDefinition(itemId.getPath()).orElse(null);
        if (item == null || item.type() != ItemType.ARMOR || item.armor() == null) {
            return false;
        }
        var model = AddonArmorModelRegistry.getModel(itemId.getPath());
        var definition = AddonArmorModelRegistry.getDefinition(itemId.getPath());
        if (model == null) {
            model = vanillaModel;
        }
        parent.copyPropertiesTo(model);
        model.setAllVisible(false);
        model.head.visible = model.hat.visible = slot == EquipmentSlot.HEAD;
        model.body.visible = slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS;
        model.leftArm.visible = model.rightArm.visible = slot == EquipmentSlot.CHEST;
        model.leftLeg.visible = model.rightLeg.visible = slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
        String layerType = slot == EquipmentSlot.LEGS ? "humanoid_leggings" : "humanoid";
        var equipment = ResourceLocation.fromNamespaceAndPath(Additions.MOD_ID, item.armor().equipment());
        List<AddonArmorEquipmentLayers.Layer> layers = definition != null && definition.texture().isPresent()
                ? List.of(new AddonArmorEquipmentLayers.Layer(definition.texture().get(), false, 0))
                : AddonArmorEquipmentLayers.get(equipment, layerType);
        int dyedColor = DyedItemColor.getOrDefault(stack, 0);
        boolean foil = stack.hasFoil();
        for (var layer : layers) {
            int color = layer.color(dyedColor);
            if (color == 0) {
                continue;
            }
            var consumer = ItemRenderer.getArmorFoilBuffer(buffers, RenderType.armorCutoutNoCull(layer.textureLocation(layerType)), foil);
            model.renderToBuffer(poses, consumer, light, OverlayTexture.NO_OVERLAY, color);
            foil = false;
        }
        return true;
    }
}
