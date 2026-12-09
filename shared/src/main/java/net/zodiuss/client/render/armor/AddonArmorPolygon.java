package net.zodiuss.client.render.armor;

import org.joml.Vector3f;
import org.joml.Vector3fc;

public record AddonArmorPolygon(Vertex[] vertices, Vector3fc normal) {
    public record Vertex(Vector3fc pos, float u, float v) {
        public Vertex(float x, float y, float z, float u, float v) {
            this(new Vector3f(x, y, z), u, v);
        }

        public Vertex remap(float u, float v) {
            return new Vertex(pos, u, v);
        }
    }
}
