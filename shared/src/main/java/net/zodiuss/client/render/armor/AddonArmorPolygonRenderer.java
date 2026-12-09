package net.zodiuss.client.render.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Vector3f;

public final class AddonArmorPolygonRenderer {
    private AddonArmorPolygonRenderer() {
    }

    public static void render(AddonArmorPolygon[] polygons, PoseStack.Pose pose, VertexConsumer consumer,
                              int light, int overlay, int color) {
        Vector3f transformed = new Vector3f();
        for (AddonArmorPolygon polygon : polygons) {
            Vector3f normal = pose.transformNormal(new Vector3f(polygon.normal()), transformed);
            float normalX = normal.x();
            float normalY = normal.y();
            float normalZ = normal.z();
            for (AddonArmorPolygon.Vertex vertex : polygon.vertices()) {
                Vector3f position = pose.pose().transformPosition(
                        vertex.pos().x() / 16.0F, vertex.pos().y() / 16.0F, vertex.pos().z() / 16.0F, transformed);
                consumer.addVertex(position.x(), position.y(), position.z(), color, vertex.u(), vertex.v(), overlay, light,
                        normalX, normalY, normalZ);
            }
        }
    }
}
