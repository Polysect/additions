package net.zodiuss.client.render.entity;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;

public class AddonProjectileEntityRenderState extends EntityRenderState {
    public Identifier texture = Identifier.withDefaultNamespace("textures/item/barrier.png");
    public final ItemStackRenderState item = new ItemStackRenderState();
    public boolean renderItemModel;
}
